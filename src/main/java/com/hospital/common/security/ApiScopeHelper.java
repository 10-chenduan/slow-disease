package com.hospital.common.security;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.PatientRecord;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 管理端医护数据范围 + 患者端本人校验。
 *
 * <p>依赖 {@link com.hospital.interceptor.JwtInterceptor} 写入的 request 属性。</p>
 * <ul>
 *   <li>userType=1 科室主任（主任医生端账号）：可传递 {@code requestedDoctorId} 过滤全院或某医生维度；不传表示不按医生收缩。</li>
 *   <li>userType=2 医生：忽略调用方传入的 doctorId/path，仅能访问 {@code scopedDoctorBizId} 对应范围。</li>
 *   <li>userType=3 患者：JWT 中的 userId 即患者主键 patient.id。</li>
 * </ul>
 */
public final class ApiScopeHelper {

    private ApiScopeHelper() {
    }

    public static Integer userType(HttpServletRequest request) {
        Object v = request.getAttribute("userType");
        if (v instanceof Integer) {
            return (Integer) v;
        }
        if (v != null) {
            try {
                return Integer.parseInt(v.toString());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    /** 患者 JWT 中与 patient 表一致的主键。 */
    public static Long scopedPatientPk(HttpServletRequest request) {
        if (!Integer.valueOf(3).equals(userType(request))) {
            return null;
        }
        return toLong(request.getAttribute("userId"));
    }

    /** 医生 JWT 中绑定的 doctor 表主键。 */
    public static Long scopedDoctorBizPk(HttpServletRequest request) {
        return toLong(request.getAttribute("scopedDoctorBizId"));
    }

    /**
     * 用于列表/API 可选 doctorId：管理员沿用请求参数；医生强制本人。
     */
    public static Long resolveDoctorScopeFilter(HttpServletRequest request, Long requestedDoctorId) {
        Integer ut = userType(request);
        if (ut == null) {
            return requestedDoctorId;
        }
        if (ut == 1) {
            return requestedDoctorId;
        }
        if (ut == 2) {
            return scopedDoctorBizPk(request);
        }
        return requestedDoctorId;
    }

    /** 形如 /admin/x/doctor/{doctorId}/... 的路径必须与当前登录医生一致。 */
    public static boolean deniesDoctorPath(HttpServletRequest request, Long pathDoctorBizId) {
        Integer ut = userType(request);
        if (ut == null || pathDoctorBizId == null) {
            return false;
        }
        if (ut != 2) {
            return false;
        }
        Long self = scopedDoctorBizPk(request);
        return self == null || !Objects.equals(self, pathDoctorBizId);
    }

    public static Result<?> forbidden(String message) {
        return Result.forbidden(message);
    }

    /** 标记为 `/patient/**` 的 REST 应由患者令牌调用，避免医护人员凭医护 JWT 误入患者写入接口。 */
    public static Result<?> requirePatientCaller(HttpServletRequest request) {
        if (!Integer.valueOf(3).equals(userType(request))) {
            return forbidden("此接口仅限患者账号访问");
        }
        return null;
    }

    /** 科室主任 / 系统管理员（userType=1）专用接口校验。 */
    public static Result<?> requireAdminCaller(HttpServletRequest request) {
        if (!Integer.valueOf(1).equals(userType(request))) {
            return forbidden("此功能仅限科室主任账号访问");
        }
        return null;
    }

    /** 断言档案归属当前患者。 */
    public static Result<?> requirePatientOwnsRecord(
            HttpServletRequest request,
            Long patientPk,
            PatientRecord rec) {
        Result<?> caller = requirePatientCaller(request);
        if (caller != null) {
            return caller;
        }
        if (patientPk == null || rec == null || rec.getPatientId() == null) {
            return forbidden("资源不存在或无权访问");
        }
        if (!patientPk.equals(rec.getPatientId())) {
            return forbidden("无权访问该档案");
        }
        return null;
    }

    public static boolean assertPatientMatches(HttpServletRequest request, Long pathOrParamPatientId) {
        if (pathOrParamPatientId == null) {
            return false;
        }
        Integer ut = userType(request);
        if (!Integer.valueOf(3).equals(ut)) {
            return false;
        }
        Long self = scopedPatientPk(request);
        return self != null && self.equals(pathOrParamPatientId);
    }

    public static Result<?> rejectUnlessPatientMatches(HttpServletRequest request, Long pathOrParamPatientId) {
        Integer ut = userType(request);
        if (!Integer.valueOf(3).equals(ut)) {
            return null;
        }
        if (!assertPatientMatches(request, pathOrParamPatientId)) {
            return forbidden("只能访问本人的患者数据");
        }
        return null;
    }

    private static Long toLong(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Long) {
            return (Long) v;
        }
        if (v instanceof Integer) {
            return ((Integer) v).longValue();
        }
        try {
            return Long.parseLong(v.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
