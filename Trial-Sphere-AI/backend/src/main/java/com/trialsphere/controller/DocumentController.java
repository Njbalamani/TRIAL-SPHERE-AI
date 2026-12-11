
package com.trialsphere.controller;
import com.trialsphere.domain.DocumentRecord; import com.trialsphere.service.DocumentService;
import org.springframework.core.io.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path; import java.util.List;
@RestController @RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService svc; public DocumentController(DocumentService svc){this.svc=svc;}
    @GetMapping public List<DocumentRecord> list(@RequestParam(required=false) Long studyId){ return svc.list(studyId); }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentRecord upload(@RequestParam(required=false) Long studyId, @RequestParam(required=false) String name,
                                 @RequestParam(required=false) String category, @RequestParam(required=false) String version,
                                 @RequestParam(required=false) String notes, @RequestPart("file") MultipartFile file){
        return svc.upload(studyId, name, category, version, notes, file);
    }
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws Exception {
        DocumentRecord r = svc.get(id); Path path = svc.path(r); Resource res = new FileSystemResource(path);
        String ct = r.getContentType()!=null? r.getContentType() : Files.probeContentType(path);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(ct!=null?ct:"application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+r.getName().replace("\"","") +"\"").body(res);
    }
}
