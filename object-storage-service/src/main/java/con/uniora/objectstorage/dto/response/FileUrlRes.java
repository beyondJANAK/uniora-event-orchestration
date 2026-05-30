package con.uniora.objectstorage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileUrlRes {
    private Long id;
    private String originalName;
    private String presignedUrl;
    private int expiresInSeconds;
}
