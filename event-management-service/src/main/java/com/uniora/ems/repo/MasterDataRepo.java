package com.uniora.ems.repo;

import com.uniora.ems.entity.MasterDataEntity;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

@NoRepositoryBean
public interface MasterDataRepo<T extends MasterDataEntity> extends GenericRepo<T, Long> {
    Optional<T> findByNameIgnoreCase(String name);
}
