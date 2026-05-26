package com.dailyflow.boot.web;

import com.dailyflow.api.dto.TranscriptionResponse;
import com.dailyflow.boot.audio.AudioTranscriptionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/audio")
public class AudioController {

    private final AudioTranscriptionService transcriptionService;

    public AudioController(AudioTranscriptionService transcriptionService) {
        this.transcriptionService = transcriptionService;
    }

    @PostMapping("/transcribe")
    public TranscriptionResponse transcribe(@RequestParam("file") MultipartFile file) {
        return transcriptionService.transcribe(file);
    }
}
