package com.mockinterview.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mockinterview.config.AppConfig;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.dataset.SourceDialog;
import com.mockinterview.entity.DialogLine;
import com.mockinterview.entity.SampleDialog;
import com.mockinterview.entity.enums.DialogTopic;
import com.mockinterview.repository.SampleDialogRepository;
import com.mockinterview.util.TextUtils;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipFile;

/**
 * Imports DailyDialog into sample_dialog / dialog_line in the background at startup. Idempotent and resumable:
 * dialogues already stored (by source id) are skipped, so an interrupted import finishes on the next start.
 */
@ApplicationScoped
public class DialogImportService {

    private static final Logger LOG = Logger.getLogger(DialogImportService.class);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Inject
    AppConfig config;

    @Inject
    SampleDialogRepository repository;

    private final AtomicBoolean importing = new AtomicBoolean(false);

    void onStart(@Observes StartupEvent event) {
        if (dataFile().isPresent()) {
            Thread.ofVirtual().name("dialog-import").start(this::importFromFile);
        }
    }

    public boolean isImporting() {
        return importing.get();
    }

    public boolean hasDataFile() {
        return dataFile().isPresent();
    }

    private Optional<Path> dataFile() {
        Path path = Path.of(config.dialogs().dataPath());
        return Files.isRegularFile(path) ? Optional.of(path) : Optional.empty();
    }

    private void importFromFile() {
        if (!importing.compareAndSet(false, true)) {
            return;
        }
        try (ZipFile zip = new ZipFile(dataFile().orElseThrow().toFile());
             InputStream in = zip.getInputStream(zip.getEntry(AppConstants.DIALOGS_ZIP_ENTRY))) {
            int added = importFrom(in);
            if (added > 0) {
                LOG.infof("Imported %d sample dialogues from DailyDialog", added);
            }
        } catch (IOException | RuntimeException e) {
            LOG.warnf("DailyDialog import failed: %s", e.getMessage());
        } finally {
            importing.set(false);
        }
    }

    /** Streams a dialogues.json array and stores new dialogues in batches. Returns how many were added. */
    public int importFrom(InputStream json) {
        Set<String> existing = QuarkusTransaction.requiringNew().call(repository::allSourceIds);
        List<SampleDialog> batch = new ArrayList<>();
        int added = 0;
        try (JsonParser parser = JSON.createParser(json)) {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                return 0;
            }
            while (parser.nextToken() == JsonToken.START_OBJECT) {
                toEntity(JSON.readValue(parser, SourceDialog.class), existing).ifPresent(batch::add);
                if (batch.size() >= AppConstants.DIALOG_IMPORT_BATCH) {
                    added += save(batch);
                }
            }
            return added + save(batch);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private int save(List<SampleDialog> batch) {
        int size = batch.size();
        if (size > 0) {
            List<SampleDialog> copy = List.copyOf(batch);
            QuarkusTransaction.requiringNew().run(() -> copy.forEach(repository::persist));
            batch.clear();
        }
        return size;
    }

    /** Keeps dialogues of 4-12 lines with a known topic; lines alternate between speaker A and B. */
    private Optional<SampleDialog> toEntity(SourceDialog source, Set<String> existing) {
        List<String> lines = source.turns() == null ? List.of()
                : source.turns().stream().map(SourceDialog.Turn::utterance).filter(u -> !TextUtils.isBlank(u)).map(String::trim).toList();
        Optional<DialogTopic> topic = source.domains() == null || source.domains().isEmpty()
                ? Optional.empty() : DialogTopic.fromSourceLabel(source.domains().get(0));
        boolean keep = topic.isPresent() && source.dialogueId() != null && !existing.contains(source.dialogueId())
                && lines.size() >= AppConstants.DIALOG_MIN_LINES && lines.size() <= AppConstants.DIALOG_MAX_LINES;
        return keep ? Optional.of(build(source.dialogueId(), topic.get(), lines)) : Optional.empty();
    }

    private SampleDialog build(String sourceId, DialogTopic topic, List<String> lines) {
        SampleDialog dialog = new SampleDialog();
        dialog.setSourceId(sourceId);
        dialog.setTopic(topic);
        for (int i = 0; i < lines.size(); i++) {
            dialog.addLine(DialogLine.of(i + 1, i % 2 == 0 ? AppConstants.SPEAKER_A : AppConstants.SPEAKER_B, lines.get(i)));
        }
        return dialog;
    }
}
