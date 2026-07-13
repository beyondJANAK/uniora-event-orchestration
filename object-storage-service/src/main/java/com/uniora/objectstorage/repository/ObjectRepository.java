package com.uniora.objectstorage.repository;

import com.uniora.objectstorage.entity.StoredObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ObjectRepository extends JpaRepository<StoredObject, Long> {
    Optional<StoredObject> findByObjectName(String objectName);
    List<StoredObject> findAllByIdIn(List<Long> ids);
}
