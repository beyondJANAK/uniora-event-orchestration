package com.uniora.ems.controller;

import com.uniora.ems.config.AuthenticatedStaff;
import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.UpdateTaskStatusReq;
import com.uniora.ems.dto.req.VolunteerTaskReq;
import com.uniora.ems.service.VolunteerTaskService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class VolunteerTaskController extends BaseController {

    private final VolunteerTaskService volunteerTaskService;
    private final AuthenticatedStaff authenticatedStaff;

    @GetMapping(ApiConstants.VolunteerTask.TASKS_URL)
    public ResponseEntity<GlobalApiRes<?>> getEventTasks(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(volunteerTaskService.getEventTasks(eventId, urn), Message.SUCCESS, "Tasks fetched"));
    }

    @PostMapping(ApiConstants.VolunteerTask.TASKS_URL)
    public ResponseEntity<GlobalApiRes<?>> createTask(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<VolunteerTaskReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(volunteerTaskService.createTask(eventId, req.getData(), urn), Message.SUCCESS, "Task created"));
    }

    @PutMapping(ApiConstants.VolunteerTask.TASKS_URL + ApiConstants.VolunteerTask.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> updateTask(@PathVariable Long eventId, @PathVariable Long id, @Valid @RequestBody GlobalApiReq<VolunteerTaskReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(volunteerTaskService.updateTask(eventId, id, req.getData(), urn), Message.SUCCESS, "Task updated"));
    }

    @DeleteMapping(ApiConstants.VolunteerTask.TASKS_URL + ApiConstants.VolunteerTask.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteTask(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        volunteerTaskService.deleteTask(eventId, id, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Task deleted"));
    }

    @GetMapping(ApiConstants.VolunteerTask.STAFF_TASKS_URL)
    public ResponseEntity<GlobalApiRes<?>> getMyTasks(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(volunteerTaskService.getMyTasks(authenticatedStaff.getStaffIdentityId(), urn), Message.SUCCESS, "Tasks fetched"));
    }

    @PutMapping(ApiConstants.VolunteerTask.STAFF_TASK_STATUS)
    public ResponseEntity<GlobalApiRes<?>> updateMyTaskStatus(@PathVariable Long taskId, @Valid @RequestBody GlobalApiReq<UpdateTaskStatusReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(volunteerTaskService.updateMyTaskStatus(authenticatedStaff.getStaffIdentityId(), taskId, req.getData(), urn), Message.SUCCESS, "Task status updated"));
    }
}
