package me.truong.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import me.truong.services.IStorageService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileUploadController {

	private final IStorageService storageService;

	@PostMapping("/upload")
	public Map<String, String> uploadFile(@RequestParam("file") MultipartFile file) {
		String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
		storageService.store(file, filename);
		System.out.println("save image "+filename);
		return Map.of("filename", filename);
	}
}
