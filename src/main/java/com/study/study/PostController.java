package com.study.study;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.study.study.post.Post;
import com.study.study.post.PostService;

import lombok.RequiredArgsConstructor;

@RequestMapping("/post")
@RequiredArgsConstructor
@Controller
public class PostController {

    private final PostService postService;

    @GetMapping("")
    public String redirectToList() {
        return "redirect:/post/list";
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {

        Page<Post> postPage = postService.getAllPosts(page, size);
        model.addAttribute("postPage", postPage);
        return "post_list";
    }

    @GetMapping("/detail/{id}")
    public String detail(Model model, @PathVariable("id") Integer id) {
        Post post = this.postService.getPost(id);
        model.addAttribute("post", post);
        return "post_detail";
    }

    @GetMapping("/create")
    public String create() {
        return "post_create";
    }

    @PostMapping("/create")
    public String create(String subject, String content,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        postService.createWithFile(subject, content, file);
        return "redirect:/post/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(Model model, @PathVariable("id") Integer id) {
        Post post = this.postService.getPost(id);
        model.addAttribute("post", post);
        return "post_edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable("id") Integer id, String subject, String content,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        this.postService.editWithFile(id, subject, content, file);
        return "redirect:/post/detail/" + id;
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id) {
        this.postService.delete(id);
        return "redirect:/post/list";
    }

    @GetMapping("/file/{id}")
    public ResponseEntity<Resource> download(@PathVariable Integer id) throws MalformedURLException {
        Post post = postService.getPost(id);
        if (post.getStoredFilename() == null) {
            return ResponseEntity.notFound().build();
        }

        Path path = Paths.get(post.getUploadPath()).resolve(post.getStoredFilename());
        UrlResource resource = new UrlResource(path.toUri());
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        String filename = URLEncoder.encode(
                Optional.ofNullable(post.getOriginalFilename()).orElse("download"),
                StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        Optional.ofNullable(post.getContentType()).orElse(MediaType.APPLICATION_OCTET_STREAM_VALUE)))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .body(resource);
    }
}
