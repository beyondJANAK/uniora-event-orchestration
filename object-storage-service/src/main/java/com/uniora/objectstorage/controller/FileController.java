package com.uniora.objectstorage.controller;

import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import com.uniora.objectstorage.constants.ApiConstants;
import com.uniora.objectstorage.dto.request.FileDeleteReq;
import com.uniora.objectstorage.dto.request.FileUploadReq;
import com.uniora.objectstorage.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLConnection;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.FILE_BASE)
public class FileController extends BaseController {

    private final FileService fileService;

    @PostMapping(value = ApiConstants.UPLOAD, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GlobalApiRes<?>> upload(@ModelAttribute FileUploadReq req) {
        return ResponseEntity.ok(
                successResponse(
                        fileService.uploadFiles(req),
                        Message.SUCCESS, "File upload success."));
    }

    @PostMapping(ApiConstants.DELETE)
    public ResponseEntity<GlobalApiRes<?>> deleteFiles(@RequestBody FileDeleteReq req) {
        return ResponseEntity.ok(
                successResponse(
                        fileService.deleteFiles(req.getFileIds()),
                        Message.SUCCESS, "File deleted successfully."));

    }

    @GetMapping(ApiConstants.GET_URL)
    public ResponseEntity<GlobalApiRes<?>> getFileUrl(@PathVariable Long id) {
        return ResponseEntity.ok(
                successResponse(
                        fileService.getFileUrl(id),
                        Message.SUCCESS, "File Presigned Url fetched."));
    }

    @GetMapping(ApiConstants.GET_FILE)
    public ResponseEntity<Resource> getFileAsResource(@PathVariable Long id) {
        Resource file = fileService.getFileAsResource(id);
        String contentType = URLConnection.getFileNameMap().getContentTypeFor(file.getFilename());
        if (contentType == null) contentType = "application/octet-stream";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(file);
    }
}
