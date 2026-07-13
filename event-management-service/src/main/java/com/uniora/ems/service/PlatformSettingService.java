package com.uniora.ems.service;

import com.uniora.ems.dto.req.PlatformSettingReq;
import com.uniora.ems.dto.res.PlatformSettingRes;
import com.uniora.ems.entity.PlatformSetting;
import com.uniora.ems.repo.PlatformSettingRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

// Single-row settings table - always reads/creates the first row rather than addressing by id,
// since there is exactly one platform-wide commission rate.
@Service
@RequiredArgsConstructor
public class PlatformSettingService {

    private static final BigDecimal DEFAULT_COMMISSION_PERCENTAGE = BigDecimal.valueOf(10);

    private final PlatformSettingRepository platformSettingRepository;
    private final String className = this.getClass().getName();

    @Transactional
    public PlatformSetting getOrCreate() {
        return platformSettingRepository.findAll().stream().findFirst()
                .orElseGet(() -> platformSettingRepository.save(
                        PlatformSetting.builder().commissionPercentage(DEFAULT_COMMISSION_PERCENTAGE).build()));
    }

    public PlatformSettingRes get(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PlatformSettingRes.builder().commissionPercentage(getOrCreate().getCommissionPercentage()).build();
    }

    @Transactional
    public PlatformSettingRes update(PlatformSettingReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        PlatformSetting setting = getOrCreate();
        setting.setCommissionPercentage(req.getCommissionPercentage());
        platformSettingRepository.save(setting);
        return PlatformSettingRes.builder().commissionPercentage(setting.getCommissionPercentage()).build();
    }
}
