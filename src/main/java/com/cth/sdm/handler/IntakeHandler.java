package com.cth.sdm.handler;

import com.cth.sdm.entity.DocumentHeader;

import java.io.InputStream;
import java.util.List;

public interface IntakeHandler {

    boolean supports(String fileExtension);

    ParsedDocumentContent parse(InputStream inputStream, String filename);

    record ParsedDocumentContent(
            String title,
            String description,
            List<ParsedSection> sections
    ) {}

    record ParsedSection(
            int order,
            String title,
            String content
    ) {}
}
