package com.ecommerce.storage.interface_;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.storage.application.command.UploadFileCommand;
import com.ecommerce.storage.application.usecase.DeleteFileUseCase;
import com.ecommerce.storage.application.usecase.UploadFileUseCase;
import com.ecommerce.storage.interface_.dto.UploadResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/files")
public class StorageController {

    private final UploadFileUseCase uploadFileUseCase;
    private final DeleteFileUseCase deleteFileUseCase;

    public StorageController(UploadFileUseCase uploadFileUseCase,
                             DeleteFileUseCase deleteFileUseCase) {
        this.uploadFileUseCase = uploadFileUseCase;
        this.deleteFileUseCase = deleteFileUseCase;
    }

    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> upload(
            @RequestParam("file") MultipartFile file) throws IOException {

        var command = new UploadFileCommand(
            file.getOriginalFilename(),
            file.getContentType(),
            file.getSize(),
            file.getInputStream()
        );

        var result = uploadFileUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(UploadResponse.from(result)));
    }

    @DeleteMapping("/{key}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        deleteFileUseCase.execute(key);
        return ResponseEntity.noContent().build();
    }
}
