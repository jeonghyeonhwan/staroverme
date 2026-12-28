package starsoverme.domain.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import starsoverme.domain.admin.dto.AdminUserListResponse;
import starsoverme.domain.admin.dto.AdminUserSuspendRequest;
import starsoverme.domain.admin.service.AdminService;

@Slf4j
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserApiController {

    private final AdminService adminService;

    // 회원 목록 페이지 반환
    @GetMapping
    public ResponseEntity<AdminUserListResponse> getUserSummary(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @ParameterObject
            @PageableDefault(page = 0, size = 10, sort = "userId", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getUserSummary(keyword, role, status, pageable));
    }

    // 회원 정지(SUSPENDED)
    @PostMapping("/{userid}/suspend")
    public void suspendUser(@PathVariable Long userid
            , @RequestBody @Valid AdminUserSuspendRequest req) {
        adminService.suspendUser(userid, req.getSuspendReason());

    }

    // 회원 정지해제(ACTIVE)
    @PostMapping("/{userid}/active")
    public void activeUser(@PathVariable Long userid) {
        adminService.activeUser(userid, null);
    }


}
