package com.uniora.ems.service;

import com.uniora.ems.dto.req.UpdateTaskStatusReq;
import com.uniora.ems.dto.req.VolunteerTaskReq;
import com.uniora.ems.dto.res.VolunteerTaskRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.entity.VolunteerTask;
import com.uniora.ems.enums.TaskStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.ems.repo.VolunteerTaskRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VolunteerTaskService {

    private final VolunteerTaskRepository taskRepository;
    private final EventRepository eventRepository;
    private final StaffIdentityRepository staffIdentityRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    public List<VolunteerTaskRes> getEventTasks(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        List<VolunteerTask> tasks = taskRepository.findByEventIdOrderByCreatedDateDesc(eventId);
        Map<Long, String> staffNames = loadStaffNames(tasks);
        return tasks.stream().map(t -> toRes(t, event.getTitle(), staffNames)).toList();
    }

    @Transactional
    public VolunteerTaskRes createTask(Long eventId, VolunteerTaskReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        VolunteerTask task = VolunteerTask.builder()
                .eventId(eventId)
                .title(req.getTitle())
                .description(req.getDescription())
                .dueAt(req.getDueAt())
                .assignedToStaffId(req.getAssignedToStaffId())
                .status(TaskStatus.PENDING)
                .build();
        task = taskRepository.save(task);
        String assignedName = resolveStaffName(task.getAssignedToStaffId());
        return toRes(task, event.getTitle(), assignedName != null ? Map.of(task.getAssignedToStaffId(), assignedName) : Map.of());
    }

    @Transactional
    public VolunteerTaskRes updateTask(Long eventId, Long taskId, VolunteerTaskReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        VolunteerTask task = EntityLookupUtil.findByIdOrThrow(taskRepository, taskId, "Task");
        if (!task.getEventId().equals(eventId)) throw new BadRequestException("Task does not belong to this event");
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setDueAt(req.getDueAt());
        task.setAssignedToStaffId(req.getAssignedToStaffId());
        task = taskRepository.save(task);
        String assignedName = resolveStaffName(task.getAssignedToStaffId());
        return toRes(task, event.getTitle(), assignedName != null ? Map.of(task.getAssignedToStaffId(), assignedName) : Map.of());
    }

    @Transactional
    public void deleteTask(Long eventId, Long taskId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        VolunteerTask task = EntityLookupUtil.findByIdOrThrow(taskRepository, taskId, "Task");
        if (!task.getEventId().equals(eventId)) throw new BadRequestException("Task does not belong to this event");
        taskRepository.delete(task);
    }

    public List<VolunteerTaskRes> getMyTasks(Long staffIdentityId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        List<VolunteerTask> tasks = taskRepository.findByAssignedToStaffIdOrderByCreatedDateDesc(staffIdentityId);
        Map<Long, String> staffNames = loadStaffNames(tasks);
        Map<Long, String> eventTitles = loadEventTitles(tasks);
        return tasks.stream().map(t -> toRes(t, eventTitles.getOrDefault(t.getEventId(), null), staffNames)).toList();
    }

    @Transactional
    public VolunteerTaskRes updateMyTaskStatus(Long staffIdentityId, Long taskId, UpdateTaskStatusReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        VolunteerTask task = EntityLookupUtil.findByIdOrThrow(taskRepository, taskId, "Task");
        if (!staffIdentityId.equals(task.getAssignedToStaffId())) {
            throw new AccessDeniedException("This task is not assigned to you");
        }
        TaskStatus status;
        try {
            status = TaskStatus.valueOf(req.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + req.getStatus());
        }
        task.setStatus(status);
        if (status == TaskStatus.COMPLETED && task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        }
        task = taskRepository.save(task);
        String eventTitle = eventRepository.findById(task.getEventId()).map(e -> e.getTitle()).orElse(null);
        return toRes(task, eventTitle, Map.of());
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You do not have access to this event's tasks");
        }
    }

    private Map<Long, String> loadStaffNames(List<VolunteerTask> tasks) {
        List<Long> ids = tasks.stream()
                .filter(t -> t.getAssignedToStaffId() != null)
                .map(VolunteerTask::getAssignedToStaffId)
                .distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return staffIdentityRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(StaffIdentity::getId, StaffIdentity::getFullName));
    }

    private Map<Long, String> loadEventTitles(List<VolunteerTask> tasks) {
        List<Long> ids = tasks.stream().map(VolunteerTask::getEventId).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        return eventRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Event::getId, Event::getTitle));
    }

    private String resolveStaffName(Long staffId) {
        if (staffId == null) return null;
        return staffIdentityRepository.findById(staffId).map(StaffIdentity::getFullName).orElse(null);
    }

    private VolunteerTaskRes toRes(VolunteerTask t, String eventTitle, Map<Long, String> staffNames) {
        return VolunteerTaskRes.builder()
                .id(t.getId())
                .eventId(t.getEventId())
                .eventTitle(eventTitle)
                .title(t.getTitle())
                .description(t.getDescription())
                .dueAt(t.getDueAt())
                .assignedToStaffId(t.getAssignedToStaffId())
                .assignedToName(t.getAssignedToStaffId() != null ? staffNames.get(t.getAssignedToStaffId()) : null)
                .status(t.getStatus().name())
                .completedAt(t.getCompletedAt())
                .createdDate(t.getCreatedDate())
                .build();
    }
}
