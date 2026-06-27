package com.uniora.ems.service;

import com.uniora.ems.dto.res.EventStaffRes;
import com.uniora.ems.dto.res.StaffIdentityRes;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.mapper.StaffIdentityMapper;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminStaffService {

    private final StaffIdentityRepository staffIdentityRepository;
    private final EventStaffRepository eventStaffRepository;
    private final StaffIdentityMapper staffIdentityMapper;
    private final String className = this.getClass().getName();

    public PaginatedRes<StaffIdentityRes> listStaff(SearchFilter filter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                staffIdentityMapper.searchStaff(filter.getPagination(), filter.getSearchValue())
        );
    }

    public StaffIdentityRes getStaff(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        StaffIdentity identity = EntityLookupUtil.findByIdOrThrow(staffIdentityRepository, id, "StaffIdentity");
        List<EventStaff> assignments = eventStaffRepository.findByStaffIdentityId(id);
        List<EventStaffRes> history = assignments.stream().map(this::toAssignmentRes).toList();
        return StaffIdentityRes.builder()
                .id(identity.getId())
                .fullName(identity.getFullName())
                .email(identity.getNormalizedEmail())
                .phone(identity.getPhone())
                .createdDate(identity.getCreatedDate())
                .totalAssignments(assignments.size())
                .history(history)
                .build();
    }

    private EventStaffRes toAssignmentRes(EventStaff s) {
        return EventStaffRes.builder()
                .id(s.getId())
                .eventId(s.getEventId())
                .staffIdentityId(s.getStaffIdentityId())
                .eventRole(s.getEventRole() != null ? s.getEventRole().name() : null)
                .assignmentNote(s.getAssignmentNote())
                .status(s.getStatus() != null ? s.getStatus().name() : null)
                .assignmentStartAt(s.getAssignmentStartAt())
                .assignmentEndAt(s.getAssignmentEndAt())
                .assignedDate(s.getAssignedDate())
                .respondedAt(s.getRespondedAt())
                .removedAt(s.getRemovedAt())
                .removalReason(s.getRemovalReason())
                .build();
    }
}
