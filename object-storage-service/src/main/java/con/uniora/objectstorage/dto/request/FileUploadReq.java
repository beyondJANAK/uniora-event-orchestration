package con.uniora.objectstorage.dto.request;

import lombok.Getter;
import lombok.Setter;
import con.uniora.objectstorage.enums.ObjectType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class FileUploadReq {
    private List<MultipartFile> files;
    private ObjectType type;
}
