package com.uniora.ems.repo;

import com.uniora.ems.entity.PlatformSetting;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

@Repository
public interface PlatformSettingRepository extends GenericRepo<PlatformSetting, Long> {
}
