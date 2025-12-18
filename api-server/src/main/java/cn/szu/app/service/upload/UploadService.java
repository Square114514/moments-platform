package cn.szu.app.service.upload;

import cn.szu.app.model.dto.upload.UploadResultDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface UploadService {
  UploadResultDTO uploadImage(MultipartFile file, Long uploaderId);
}
