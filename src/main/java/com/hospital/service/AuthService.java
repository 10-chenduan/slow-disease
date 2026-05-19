package com.hospital.service;

import com.hospital.domain.entity.Doctor;
import com.hospital.domain.entity.Patient;
import com.hospital.domain.entity.SysUser;
import com.hospital.mapper.DoctorMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.SysUserMapper;
import com.hospital.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务。
 *
 * <p>职责边界：</p>
 * <ul>
 *   <li>登录校验（医护/患者）</li>
 *   <li>注册流程（患者/医生）</li>
 *   <li>签发 JWT 与构造前端登录态载荷</li>
 * </ul>
 */
@Slf4j
@Service
@Transactional
public class AuthService {
    
    @Autowired
    private SysUserMapper sysUserRepository;
    
    @Autowired
    private PatientMapper patientRepository;
    
    @Autowired
    private DoctorMapper doctorRepository;
    
    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 验证密码：BCrypt → MD5兜底，匹配后自动升级旧哈希。
     */
    private boolean verifyAndUpgrade(SysUser user, String rawPassword) {
        String stored = user.getPassword();
        if (stored != null && stored.startsWith("$2")) {
            // 已是BCrypt格式，直接校验
            return passwordEncoder.matches(rawPassword, stored);
        }
        // 旧MD5格式：比对后自动升级
        String md5Input = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
        if (stored != null && stored.equals(md5Input)) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            return true;
        }
        return false;
    }
    
    /**
     * 管理员登录
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录结果
     */
    public Map<String, Object> adminLogin(String username, String password) {
        // 查找系统用户（管理员或医生）
        SysUser user = sysUserRepository.findByUsernameAndStatus(username, 1).orElse(null);
        if (user == null) {
            // 兼容历史演示库：doctor 表存在但 sys_user 缺失时，按约定默认密码自动补建医生账号
            user = tryProvisionDoctorLoginUser(username, password);
        }
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证用户类型（1-系统管理员，2-医生）
        if (user.getUserType() != 1 && user.getUserType() != 2) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码（BCrypt + MD5兜底，旧密码自动升级）
        if (!verifyAndUpgrade(user, password)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        sysUserRepository.save(user);
        
        // 生成JWT令牌
        String role = user.getUserType() == 1 ? "admin" : "doctor";
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), role, user.getUserType(),
                user.getDoctorId());
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", role);
        result.put("userType", user.getUserType());
        result.put("doctorId", user.getDoctorId());
        result.put("token", token);
        
        return result;
    }

    /**
     * 尝试为演示医生账号补建 sys_user（如 doctor1 -> D001）。
     */
    private SysUser tryProvisionDoctorLoginUser(String username, String rawPassword) {
        if (username == null || !username.startsWith("doctor")) {
            return null;
        }
        String serialPart = username.substring("doctor".length());
        if (serialPart.isEmpty() || !serialPart.chars().allMatch(Character::isDigit)) {
            return null;
        }

        int serial = Integer.parseInt(serialPart);
        if (serial <= 0) {
            return null;
        }

        String doctorNo = String.format("D%03d", serial);
        Doctor doctor = doctorRepository.findByDoctorNo(doctorNo).orElse(null);
        if (doctor == null || doctor.getStatus() == null || doctor.getStatus() != 1) {
            return null;
        }

        final String defaultPassword = "123456";
        if (!defaultPassword.equals(rawPassword)) {
            return null;
        }

        SysUser newUser = new SysUser();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(defaultPassword));
        newUser.setRealName(doctor.getName());
        newUser.setUserType(2);
        newUser.setDoctorId(doctor.getId());
        newUser.setPhone(doctor.getPhone());
        newUser.setEmail(doctor.getEmail());
        newUser.setStatus(1);
        newUser.setLastLoginTime(LocalDateTime.now());
        return sysUserRepository.save(newUser);
    }
    
    /**
     * 患者登录
     * @param username 用户名（患者编号）
     * @param password 密码
     * @return 登录结果
     */
    public Map<String, Object> patientLogin(String username, String password) {
        // 查找系统用户
        SysUser user = sysUserRepository.findByUsernameAndStatus(username, 1).orElse(null);

        Patient patient;
        if (user != null) {
            if (user.getUserType() != 3) {
                throw new RuntimeException("用户名或密码错误");
            }
            patient = patientRepository.findById(user.getPatientId())
                    .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

            // 验证密码：BCrypt → MD5兜底 → 身份证后6位兜底
            boolean passwordOk = verifyAndUpgrade(user, password);
            if (!passwordOk) {
                // 身份证后6位兜底：MD5(suffix6) == MD5(input) 即 suffix6 == input
                String idCard = patient.getIdCard() == null ? "" : patient.getIdCard().trim();
                if (idCard.length() >= 6) {
                    String suffix6 = idCard.substring(idCard.length() - 6);
                    if (suffix6.equals(password)) {
                        user.setPassword(passwordEncoder.encode(password));
                        passwordOk = true;
                    }
                }
            }
            if (!passwordOk) {
                throw new RuntimeException("用户名或密码错误");
            }
        } else {
            patient = patientRepository.findByPatientNo(username)
                    .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

            if (patient.getStatus() != 1) {
                throw new RuntimeException("用户名或密码错误");
            }

            // 患者首次登录：密码默认为身份证号后6位
            String idCard = patient.getIdCard() == null ? "" : patient.getIdCard().trim();
            if (idCard.length() < 6) {
                throw new RuntimeException("用户名或密码错误");
            }
            String suffix6 = idCard.substring(idCard.length() - 6);
            // 同时支持：旧系统用MD5存储时，已存在sys_user的密码可能是MD5(suffix6)
            if (!suffix6.equals(password)) {
                String md5Input = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
                String md5Suffix = DigestUtils.md5DigestAsHex(suffix6.getBytes(StandardCharsets.UTF_8));
                if (!md5Input.equals(md5Suffix)) {
                    throw new RuntimeException("用户名或密码错误");
                }
            }

            SysUser newUser = new SysUser();
            newUser.setUsername(patient.getPatientNo());
            newUser.setPassword(passwordEncoder.encode(password));
            newUser.setRealName(patient.getName());
            newUser.setUserType(3);
            newUser.setPatientId(patient.getId());
            newUser.setPhone(patient.getPhone());
            newUser.setStatus(1);
            newUser.setLastLoginTime(LocalDateTime.now());
            user = sysUserRepository.save(newUser);
        }
        
        // 更新最后登录时间（如果 sys_user 已存在）
        if (user != null) {
            user.setLastLoginTime(LocalDateTime.now());
            sysUserRepository.save(user);
        }
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(patient.getId(), patient.getPatientNo(), "patient", 3, null);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("id", patient.getId());
        result.put("patientNo", patient.getPatientNo());
        result.put("name", patient.getName());
        result.put("role", "patient");
        result.put("patientId", patient.getId());
        result.put("token", token);
        
        return result;
    }
    
    /**
     * 患者注册
     * @param registerForm 注册表单
     * @return 注册结果
     */
    public Map<String, Object> patientRegister(Map<String, Object> registerForm) {
        String name = (String) registerForm.get("name");
        Integer gender = Integer.valueOf(registerForm.get("gender").toString());
        String birthDateStr = (String) registerForm.get("birthDate");
        String idCard = (String) registerForm.get("idCard");
        String phone = (String) registerForm.get("phone");
        String password = (String) registerForm.get("password");
        String address = (String) registerForm.get("address");
        
        // 验证必填字段
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("姓名不能为空");
        }
        if (gender == null || (gender != 1 && gender != 2)) {
            throw new RuntimeException("性别无效");
        }
        if (birthDateStr == null || birthDateStr.trim().isEmpty()) {
            throw new RuntimeException("出生日期不能为空");
        }
        if (idCard == null || idCard.trim().isEmpty()) {
            throw new RuntimeException("身份证号不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        if (password.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        
        // 检查身份证号是否已存在
        if (patientRepository.findByIdCard(idCard).isPresent()) {
            throw new RuntimeException("该身份证号已被注册");
        }
        
        // 检查手机号是否已存在
        if (phone != null && !phone.trim().isEmpty()) {
            if (!patientRepository.findByPhone(phone).isEmpty()) {
                throw new RuntimeException("该手机号已被注册");
            }
        }
        
        // 解析出生日期
        LocalDate birthDate;
        try {
            birthDate = LocalDate.parse(birthDateStr);
        } catch (Exception e) {
            throw new RuntimeException("出生日期格式错误");
        }
        
        // 生成患者编号
        String patientNo = generatePatientNo();
        
        // 创建患者
        Patient patient = new Patient();
        patient.setPatientNo(patientNo);
        patient.setName(name);
        patient.setGender(gender);
        patient.setBirthDate(birthDate);
        patient.setIdCard(idCard);
        patient.setPhone(phone);
        patient.setAddress(address);
        patient.setStatus(1);
        patient = patientRepository.save(patient);
        
        // 创建系统用户（用于登录）
        SysUser sysUser = new SysUser();
        sysUser.setUsername(patientNo);
        sysUser.setPassword(passwordEncoder.encode(password));
        sysUser.setRealName(name);
        sysUser.setUserType(3); // 患者
        sysUser.setPatientId(patient.getId());
        sysUser.setPhone(phone);
        sysUser.setStatus(1);
        sysUserRepository.save(sysUser);
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(patient.getId(), patientNo, "patient", 3, null);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("id", patient.getId());
        result.put("patientNo", patient.getPatientNo());
        result.put("name", patient.getName());
        result.put("role", "patient");
        result.put("patientId", patient.getId());
        result.put("token", token);
        
        return result;
    }
    
    /**
     * 医护注册
     * @param registerForm 注册表单
     * @return 注册结果
     */
    public Map<String, Object> doctorRegister(Map<String, Object> registerForm) {
        String username = (String) registerForm.get("username");
        String password = (String) registerForm.get("password");
        String realName = (String) registerForm.get("realName");
        Integer gender = Integer.valueOf(registerForm.get("gender").toString());
        String title = (String) registerForm.get("title");
        String department = (String) registerForm.get("department");
        String phone = (String) registerForm.get("phone");
        String email = (String) registerForm.get("email");
        String specialty = (String) registerForm.get("specialty");
        
        // 验证必填字段
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        if (password.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        if (realName == null || realName.trim().isEmpty()) {
            throw new RuntimeException("真实姓名不能为空");
        }
        if (gender == null || (gender != 1 && gender != 2)) {
            throw new RuntimeException("性别无效");
        }
        if (department == null || department.trim().isEmpty()) {
            throw new RuntimeException("科室不能为空");
        }
        
        // 检查用户名是否已存在
        if (sysUserRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 生成工号
        String doctorNo = generateDoctorNo();
        
        // 创建医生
        Doctor doctor = new Doctor();
        doctor.setDoctorNo(doctorNo);
        doctor.setName(realName);
        doctor.setGender(gender);
        doctor.setTitle(title);
        doctor.setDepartment(department);
        doctor.setPhone(phone);
        doctor.setEmail(email);
        doctor.setSpecialty(specialty);
        doctor.setStatus(1);
        doctor = doctorRepository.save(doctor);
        
        // 创建系统用户
        SysUser sysUser = new SysUser();
        sysUser.setUsername(username);
        sysUser.setPassword(passwordEncoder.encode(password));
        sysUser.setRealName(realName);
        sysUser.setUserType(2); // 医生
        sysUser.setDoctorId(doctor.getId());
        sysUser.setPhone(phone);
        sysUser.setEmail(email);
        sysUser.setStatus(1);
        sysUserRepository.save(sysUser);
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(sysUser.getId(), username, "doctor", 2, doctor.getId());
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("id", sysUser.getId());
        result.put("username", sysUser.getUsername());
        result.put("realName", sysUser.getRealName());
        result.put("role", "doctor");
        result.put("userType", 2);
        result.put("doctorId", doctor.getId());
        result.put("token", token);
        
        return result;
    }
    
    /**
     * 生成患者编号（P + 日期 + 时间片段）。
     *
     * <p>这里用"重试最多10次"的方式规避极端并发下的重复值，
     * 最终唯一性仍由数据库约束兜底更可靠。</p>
     */
    private String generatePatientNo() {
        String prefix = "P";
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        String patientNo = prefix + dateStr + timestamp;
        
        // 检查是否已存在，如果存在则重新生成
        int retry = 0;
        while (patientRepository.findByPatientNo(patientNo).isPresent() && retry < 10) {
            timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
            patientNo = prefix + dateStr + timestamp;
            retry++;
        }
        
        return patientNo;
    }
    
    /**
     * 生成医生工号（D + 日期 + 时间片段），策略同患者编号。
     */
    private String generateDoctorNo() {
        String prefix = "D";
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        String doctorNo = prefix + dateStr + timestamp;
        
        // 检查是否已存在，如果存在则重新生成
        int retry = 0;
        while (doctorRepository.findByDoctorNo(doctorNo).isPresent() && retry < 10) {
            timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
            doctorNo = prefix + dateStr + timestamp;
            retry++;
        }
        
        return doctorNo;
    }
}

