package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.AddEventImagesReq;
import com.uniora.ems.dto.req.ReorderImagesReq;
import com.uniora.ems.service.EventImageService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Image.IMAGES_URL)
public class EventImageController extends BaseController {
    private final EventImageService eventImageService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> addImages(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<AddEventImagesReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventImageService.addImages(eventId, req.getData(), urn),
                        Message.SAVE, "Event images"));
    }

    @DeleteMapping(ApiConstants.Image.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteImage(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventImageService.deleteImage(eventId, id, urn),
                        Message.DELETED, "Event image"));
    }

    @PatchMapping(ApiConstants.Image.REORDER)
    public ResponseEntity<GlobalApiRes<?>> reorderImages(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<ReorderImagesReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventImageService.reorderImages(eventId, req.getData(), urn),
                        Message.UPDATE, "Image order"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listImages(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventImageService.listImages(eventId, urn),
                        Message.SUCCESS, "Event images fetched"));
    }
}
