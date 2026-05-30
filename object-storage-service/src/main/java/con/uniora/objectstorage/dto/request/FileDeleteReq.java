package con.uniora.objectstorage.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FileDeleteReq {
    private List<Long> fileIds;
}
