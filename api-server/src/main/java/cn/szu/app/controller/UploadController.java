package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.upload.UploadResultDTO;
import cn.szu.app.model.dto.upload.VideoUploadResultDTO;
import cn.szu.app.service.upload.UploadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
  private final UploadService uploadService;

  public UploadController(UploadService uploadService) {
    this.uploadService = uploadService;
  }

  @PostMapping("/image")
  public ApiResponse<UploadResultDTO> uploadImage(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
      UploadResultDTO uploadResultDTO = uploadService.uploadImage(file, (Long)request.getAttribute("currUserId"));
      return ApiResponse.ok(uploadResultDTO);
  }

  @PostMapping("/video")
  public ApiResponse<VideoUploadResultDTO> uploadVideo(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
    VideoUploadResultDTO videoUploadResultDTO = uploadService.uploadVideo(file, (Long)request.getAttribute("currUserId"));
    return ApiResponse.ok(videoUploadResultDTO);
  }

}
