package com.ai.analyzer.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SSEService {

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter createEmitter(String jobId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.put(jobId, emitter);

        emitter.onCompletion(() -> emitters.remove(jobId));
        emitter.onTimeout(() -> emitters.remove(jobId));
        emitter.onError((ex) -> emitters.remove(jobId));

        return emitter;
    }

    public void sendProgress(String jobId, String message) {
        SseEmitter emitter = emitters.get(jobId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("progress")
                        .data(message));
            } catch (IOException e) {
                emitters.remove(jobId);
            }
        }
    }

    public void sendError(String jobId, String error) {
        SseEmitter emitter = emitters.get(jobId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data(error));
                emitter.complete();
            } catch (IOException e) {
                // Ignore
            } finally {
                emitters.remove(jobId);
            }
        }
    }

    public void complete(String jobId, String result) {
        SseEmitter emitter = emitters.get(jobId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("complete")
                        .data(result));
                emitter.complete();
            } catch (IOException e) {
                // Ignore
            } finally {
                emitters.remove(jobId);
            }
        }
    }
}

