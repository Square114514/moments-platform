package cn.szu.app.service;

import cn.szu.app.model.dto.UploadResultDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface UploadService {
  UploadResultDTO uploadImage(MultipartFile file, Long uploaderId);
}
