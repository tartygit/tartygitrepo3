package com.cth.sdm.handler;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class XmlIntakeHandler implements IntakeHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "xml".equalsIgnoreCase(fileExtension);
    }

    @Override
    public ParsedDocumentContent parse(InputStream inputStream, String filename) {
        List<ParsedSection> sections = new ArrayList<>();
        String title = filename;

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList sectionList = doc.getElementsByTagName("section");
            if (sectionList.getLength() > 0) {
                for (int i = 0; i < sectionList.getLength(); i++) {
                    Node node = sectionList.item(i);
                    String secTitle = "Section " + (i + 1);
                    String secContent = node.getTextContent();
                    if (node.getAttributes() != null && node.getAttributes().getNamedItem("title") != null) {
                        secTitle = node.getAttributes().getNamedItem("title").getNodeValue();
                    }
                    sections.add(new ParsedSection(i + 1, secTitle, secContent.trim()));
                }
            } else {
                sections.add(new ParsedSection(1, "XML Raw Content", doc.getDocumentElement().getTextContent().trim()));
            }
        } catch (Exception e) {
            sections.add(new ParsedSection(1, "Parse Error", "Failed to parse XML document: " + e.getMessage()));
        }

        return new ParsedDocumentContent(title, "XML Ingested Document", sections);
    }
}
