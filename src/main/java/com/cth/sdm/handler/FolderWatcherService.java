package com.cth.sdm.handler;

import com.cth.sdm.entity.AuditTrail;
import com.cth.sdm.entity.DocumentHeader;
import com.cth.sdm.entity.DocumentSection;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.DocumentHeaderRepository;
import com.cth.sdm.service.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FolderWatcherService {

    private final List<IntakeHandler> intakeHandlers;
    private final DocumentHeaderRepository documentHeaderRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final SystemSettingService settingService;

    @Value("${sdm.watch.folder:./watch_folder}")
    private String watchFolderPath;

    @Value("${sdm.watch.processed:./watch_folder/processed}")
    private String processedFolderPath;

    @Value("${sdm.watch.failed:./watch_folder/failed}")
    private String failedFolderPath;

    @Scheduled(fixedDelay = 5000)
    public void scanFolder() {
        File watchDir = new File(watchFolderPath);
        if (!watchDir.exists()) {
            watchDir.mkdirs();
        }

        File processedDir = new File(processedFolderPath);
        if (!processedDir.exists()) processedDir.mkdirs();

        File failedDir = new File(failedFolderPath);
        if (!failedDir.exists()) failedDir.mkdirs();

        File[] files = watchDir.listFiles(f -> f.isFile() && !f.isHidden());
        if (files == null || files.length == 0) return;

        for (File file : files) {
            processFile(file, processedDir, failedDir);
        }
    }

    private void processFile(File file, File processedDir, File failedDir) {
        String filename = file.getName();
        String ext = getFileExtension(filename);

        IntakeHandler handler = intakeHandlers.stream()
                .filter(h -> h.supports(ext))
                .findFirst()
                .orElse(null);

        if (handler == null) {
            System.err.println("No suitable handler found for file: " + filename);
            moveFile(file, failedDir);
            return;
        }

        try (InputStream is = new FileInputStream(file)) {
            IntakeHandler.ParsedDocumentContent parsed = handler.parse(is, filename);

            String appCode = settingService.getSetting("APP_CODE", "SDM");

            DocumentHeader header = DocumentHeader.builder()
                    .appCode(appCode)
                    .docIdCode("P101")
                    .phaseNum(1)
                    .phaseName("Phase 1: Project Initiation & Planning")
                    .deliverableTitle(parsed.title())
                    .description(parsed.description())
                    .versionNum("1.0")
                    .docCode("DOC-AUTO-" + System.currentTimeMillis())
                    .status("SUBMITTED_PENDING_APPROVAL")
                    .makerUsername("watcher_service")
                    .filePath(file.getAbsolutePath())
                    .fileType(ext)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            for (IntakeHandler.ParsedSection sec : parsed.sections()) {
                DocumentSection section = DocumentSection.builder()
                        .sectionOrder(sec.order())
                        .sectionTitle(sec.title())
                        .sectionContent(sec.content())
                        .build();
                header.addSection(section);
            }

            DocumentHeader saved = documentHeaderRepository.save(header);

            auditTrailRepository.save(AuditTrail.builder()
                    .actionType("WATCHER_INGEST")
                    .entityName("DocumentHeader")
                    .entityId(saved.getId().toString())
                    .performedBy("SYSTEM_WATCHER")
                    .details("Auto-ingested document " + filename + " using " + handler.getClass().getSimpleName())
                    .eventTimestamp(LocalDateTime.now())
                    .build());

            moveFile(file, processedDir);
            System.out.println("Successfully ingested and archived file: " + filename);

        } catch (Exception e) {
            System.err.println("Error processing file " + filename + ": " + e.getMessage());
            moveFile(file, failedDir);
        }
    }

    private void moveFile(File file, File targetDir) {
        try {
            Path destPath = targetDir.toPath().resolve(file.getName());
            Files.move(file.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("Failed to move file " + file.getName() + ": " + e.getMessage());
        }
    }

    private String getFileExtension(String name) {
        int idx = name.lastIndexOf('.');
        return idx > 0 ? name.substring(idx + 1) : "";
    }
}
