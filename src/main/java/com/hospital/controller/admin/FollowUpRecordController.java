package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.FollowUpRecord;
import com.hospital.service.FollowUpRecordService;

import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 管理端或患者端 REST 接口：FollowUpRecordController。详情见 Swagger 与路径注解。
 */

@RestController
@RequestMapping("/admin/follow-up-record")
@Tag(name = "随访记录管理", description = "管理端随访记录相关接口")
@SecurityRequirement(name = "JWT令牌")
public class FollowUpRecordController {

    private final FollowUpRecordService followUpRecordService;

    public FollowUpRecordController(FollowUpRecordService followUpRecordService) {
        this.followUpRecordService = followUpRecordService;
    }

    /** 新增随访记录。 */
    @PostMapping
    public Result<FollowUpRecord> save(@RequestBody FollowUpRecord followUpRecord) {
        return Result.success(followUpRecordService.save(followUpRecord));
    }

    /** 更新随访记录。 */
    @PutMapping
    public Result<FollowUpRecord> update(@RequestBody FollowUpRecord followUpRecord) {
        return Result.success(followUpRecordService.update(followUpRecord));
    }

    /** 按ID查询随访记录详情。 */
    @GetMapping("/{id}")
    public Result<FollowUpRecord> findById(@PathVariable Long id) {
        return Result.success(followUpRecordService.findById(id));
    }

    /** 查询某患者档案下的随访记录列表。 */
    @GetMapping("/patient-record/{patientRecordId}")
    public Result<List<FollowUpRecord>> findByPatientRecordId(@PathVariable Long patientRecordId) {
        return Result.success(followUpRecordService.findByPatientRecordId(patientRecordId));
    }

    /** 条件分页查询随访记录。 */
    @GetMapping("/page")
    public Result<Page<FollowUpRecord>> findPage(HttpServletRequest request,
                                                 @RequestParam(required = false) Long patientRecordId,
                                                 @RequestParam(required = false) Long doctorId,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(followUpRecordService.findPage(patientRecordId, scoped, startDate, endDate, page, size));
    }

    /** 删除随访记录。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        followUpRecordService.delete(id);
        return Result.success("删除成功");
    }

    /** 统计随访记录（按医生与日期范围）。 */
    @GetMapping("/statistics")
    public Result<Object> getStatistics(HttpServletRequest request,
                                        @RequestParam(required = false) Long doctorId,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(followUpRecordService.getStatistics(scoped, startDate, endDate));
    }
}
