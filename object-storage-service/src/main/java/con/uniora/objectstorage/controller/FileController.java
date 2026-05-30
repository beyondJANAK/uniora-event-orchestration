package con.uniora.objectstorage.controller;

import con.uniora.objectstorage.constants.ApiConstants;
import con.uniora.objectstorage.dto.request.FileDeleteReq;
import con.uniora.objectstorage.dto.request.FileUploadReq;
import con.uniora.objectstorage.dto.response.FileUploadRes;
import con.uniora.objectstorage.dto.response.FileUrlRes;
import con.uniora.objectstorage.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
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

import java.io.IOException;
import java.net.URLConnection;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.FILE_BASE)
public class FileController {

    private final FileService fileService;

    @PostMapping(value = ApiConstants.UPLOAD, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(@ModelAttribute FileUploadReq req) {
        List<FileUploadRes> results = fileService.uploadFiles(req);
        return ResponseEntity.ok(Map.of("success", true, "message", "Files uploaded", "data", results));
    }

    @PostMapping(ApiConstants.DELETE)
    public ResponseEntity<Map<String, Object>> deleteFiles(@RequestBody FileDeleteReq req) {
        boolean deleted = fileService.deleteFiles(req.getFileIds());
        return ResponseEntity.ok(Map.of("success", true, "message", "Files deleted", "data", deleted));
    }

    @GetMapping(ApiConstants.GET_URL)
    public ResponseEntity<Map<String, Object>> getFileUrl(@PathVariable Long id) {
        FileUrlRes res = fileService.getFileUrl(id);
        return ResponseEntity.ok(Map.of("success", true, "data", res));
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
