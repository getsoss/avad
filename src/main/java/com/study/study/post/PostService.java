package com.study.study.post;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class PostService {
    
    private final PostRepository postRepository;

    public List<Post> getList() {
        return this.postRepository.findAll();
    }

    public Page<Post> getAllPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return postRepository.findAll(pageable);
    }

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public void createWithFile(String subject, String content, MultipartFile file)throws IOException {
        Post post = new Post();
        post.setSubject(subject);
        post.setContent(content);
        post.setCreateDate(LocalDateTime.now());
        if (file != null && !file.isEmpty()) {
            String original = file.getOriginalFilename();
            String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf(".")) : "";
            String stored = UUID.randomUUID().toString() + ext;
      
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
      
            Path target = dir.resolve(stored);
            file.transferTo(target.toFile());
      
            post.setOriginalFilename(original);
            post.setStoredFilename(stored);
            post.setContentType(file.getContentType());
            post.setFileSize(file.getSize());
            post.setUploadPath(dir.toString());
          }
      
          postRepository.save(post);

    }

    public Post getPost(Integer id) {
        Optional<Post> post = this.postRepository.findById(id);
        if(post.isPresent()) {
            return post.get();
        } else {
            throw new DataNotFoundException("post not found");
        }
    }

    public void create(String subject, String content) {
        Post p = new Post();
        p.setSubject(subject);
        p.setContent(content);
        p.setCreateDate(LocalDateTime.now());
        this.postRepository.save(p);
    }

    public void edit(Integer id, String subject, String content){
        Post p = this.getPost(id);
        p.setSubject(subject);
        p.setContent(content);
        this.postRepository.save(p);
    }

    public void editWithFile(Integer id, String subject, String content, MultipartFile file) throws IOException {
        Post post = this.getPost(id);
        post.setSubject(subject);
        post.setContent(content);

        if (file != null && !file.isEmpty()) {
            // 준비: 업로드 디렉터리 보장
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);

            // 이전 파일 삭제(있으면)
            if (post.getUploadPath() != null && post.getStoredFilename() != null) {
                Path oldPath = Paths.get(post.getUploadPath()).resolve(post.getStoredFilename());
                try {
                    Files.deleteIfExists(oldPath);
                } catch (IOException ignored) {
                    // 삭제 실패는 신규 저장을 막지 않음
                }
            }

            // 새 파일 저장 및 메타데이터 업데이트
            String original = file.getOriginalFilename();
            String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf(".")) : "";
            String stored = UUID.randomUUID().toString() + ext;

            Path target = dir.resolve(stored);
            file.transferTo(target.toFile());

            post.setOriginalFilename(original);
            post.setStoredFilename(stored);
            post.setContentType(file.getContentType());
            post.setFileSize(file.getSize());
            post.setUploadPath(dir.toString());
        }

        this.postRepository.save(post);
    }

    public void delete(Integer id){
        Post p = this.getPost(id);
        this.postRepository.delete(p);
    }
}
