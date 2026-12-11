package com.trialsphere.repository;
import com.trialsphere.domain.RecruitmentCampaign; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface RecruitmentCampaignRepository extends JpaRepository<RecruitmentCampaign, Long> {
    List<RecruitmentCampaign> findByStudyId(Long studyId);
}
