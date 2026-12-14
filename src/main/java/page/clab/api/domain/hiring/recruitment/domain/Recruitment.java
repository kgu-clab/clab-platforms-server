package page.clab.api.domain.hiring.recruitment.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import page.clab.api.domain.hiring.application.domain.ApplicationType;
import page.clab.api.domain.hiring.recruitment.application.dto.request.RecruitmentUpdateRequestDto;
import page.clab.api.global.exception.BaseException;
import page.clab.api.global.exception.ErrorCode;

@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Recruitment {

    private static final long RESULT_VIEW_DAYS = 7;

    private Long id;
    private String title;
    private String teamIntroduction;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime announcementDate;
    private String processTimeline;
    private ApplicationType applicationType;
    private String jobDescription;
    private String target;
    private RecruitmentStatus status;
    private Boolean isDeleted;
    private LocalDateTime updatedAt;

    public void update(RecruitmentUpdateRequestDto recruitmentUpdateRequestDto) {
        Optional.ofNullable(recruitmentUpdateRequestDto.getTitle()).ifPresent(this::setTitle);
        Optional.ofNullable(recruitmentUpdateRequestDto.getTeamIntroduction()).ifPresent(this::setTeamIntroduction);
        Optional.ofNullable(recruitmentUpdateRequestDto.getStartDate()).ifPresent(this::setStartDate);
        Optional.ofNullable(recruitmentUpdateRequestDto.getEndDate()).ifPresent(this::setEndDate);
        Optional.ofNullable(recruitmentUpdateRequestDto.getAnnouncementDate()).ifPresent(this::setAnnouncementDate);
        Optional.ofNullable(recruitmentUpdateRequestDto.getProcessTimeline()).ifPresent(this::setProcessTimeline);
        Optional.ofNullable(recruitmentUpdateRequestDto.getApplicationType()).ifPresent(this::setApplicationType);
        Optional.ofNullable(recruitmentUpdateRequestDto.getJobDescription()).ifPresent(this::setJobDescription);
        Optional.ofNullable(recruitmentUpdateRequestDto.getTarget()).ifPresent(this::setTarget);
    }

    public void delete() {
        this.isDeleted = true;
    }

    public void updateStatus(RecruitmentStatus status) {
        this.status = status;
    }

    public void validateRecruiting() {
        LocalDateTime now = LocalDateTime.now();
        if (!status.isRecruiting()) {
            throw new BaseException(ErrorCode.RECRUITMENT_NOT_ACTIVE, "진행 중인 모집 공고가 아닙니다.");
        }
        if (now.isBefore(startDate) || now.isAfter(endDate)) {
            throw new BaseException(ErrorCode.RECRUITMENT_NOT_ACTIVE, "모집 기간이 아닙니다.");
        }
    }

    public void validateDateRange() {
        if (startDate.isAfter(endDate)) {
            throw new BaseException(ErrorCode.INVALID_DATE_RANGE);
        }
        if (announcementDate != null && endDate.isAfter(announcementDate)) {
            throw new BaseException(ErrorCode.INVALID_DATE_RANGE, "합격자 발표일은 모집 종료일 이후여야 합니다.");
        }
    }

    /**
     * 합격자 발표일부터 7일 동안만 합격 여부를 조회할 수 있습니다.
     * 발표일이 없는 기존 공고는 모집 종료일을 발표일로 사용합니다.
     *
     * @throws BaseException 발표 전이거나 발표일로부터 7일이 지난 경우 {@code ErrorCode.INVALID_RECRUITMENT_CLOSURE_WINDOW}
     */
    public void validateAnnouncementPeriod() {
        LocalDateTime openAt = getEffectiveAnnouncementDate();
        LocalDate lastDay = openAt.toLocalDate().plusDays(RESULT_VIEW_DAYS);

        if (LocalDateTime.now().isBefore(openAt) || LocalDate.now().isAfter(lastDay)) {
            throw new BaseException(ErrorCode.INVALID_RECRUITMENT_CLOSURE_WINDOW);
        }
    }

    public LocalDateTime getEffectiveAnnouncementDate() {
        return announcementDate != null ? announcementDate : endDate;
    }
}
