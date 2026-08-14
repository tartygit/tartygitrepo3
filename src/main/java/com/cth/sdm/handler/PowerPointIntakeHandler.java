package com.cth.sdm.handler;

import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class PowerPointIntakeHandler implements IntakeHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "pptx".equalsIgnoreCase(fileExtension) || "ppt".equalsIgnoreCase(fileExtension);
    }

    @Override
    public ParsedDocumentContent parse(InputStream inputStream, String filename) {
        List<ParsedSection> sections = new ArrayList<>();
        String title = filename;

        try (XMLSlideShow ppt = new XMLSlideShow(inputStream)) {
            int slideNum = 1;
            for (XSLFSlide slide : ppt.getSlides()) {
                StringBuilder slideText = new StringBuilder();
                String slideTitle = "Slide " + slideNum;

                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape textShape) {
                        String txt = textShape.getText();
                        if (slideTitle.equals("Slide " + slideNum) && !txt.isBlank()) {
                            slideTitle = txt.split("\n")[0];
                        } else {
                            slideText.append(txt).append("\n");
                        }
                    }
                }

                sections.add(new ParsedSection(slideNum, slideTitle, slideText.toString().trim()));
                slideNum++;
            }
        } catch (Exception e) {
            sections.add(new ParsedSection(1, "Parse Error", "Failed to parse PowerPoint presentation: " + e.getMessage()));
        }

        return new ParsedDocumentContent(title, "PowerPoint Ingested Presentation", sections);
    }
}
