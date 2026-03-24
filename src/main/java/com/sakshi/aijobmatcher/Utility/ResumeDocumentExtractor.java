package com.sakshi.aijobmatcher.Utility;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.detect.Detector;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ResumeDocumentExtractor {
    // Detecting the document type by using Detector
    public static String detectDocType(byte[] fileBytes) throws IOException {
        Tika tika = new Tika();
        try (InputStream stream = new ByteArrayInputStream(fileBytes)) {
            return tika.detect(stream);
        }
    }


    public static String extractContent(byte[] fileBytes) throws IOException, TikaException, SAXException {
//        Parser parser = new AutoDetectParser();
//        BodyContentHandler handler = new BodyContentHandler(-1);
//
//        try (InputStream stream = new ByteArrayInputStream(fileBytes)) {
//            parser.parse(stream, handler, null, new ParseContext());
//        }
//        return handler.toString();

        Tika tika = new Tika();
        try(InputStream stream = new ByteArrayInputStream(fileBytes)){
            return tika.parseToString(stream);
        }
    }
}
