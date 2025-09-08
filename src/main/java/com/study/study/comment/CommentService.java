package com.study.study.comment;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.study.study.post.DataNotFoundException;
import com.study.study.post.Post;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CommentService {
    private final CommentRepository commentRepository;


    public Comment getComment(Integer id) {
        return this.commentRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("댓글을 찾을 수 없습니다."));
    }

    public void create(Post post, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("댓글 내용은 비어있을 수 없습니다.");
        }
        
        Comment comment = new Comment();
        comment.setContent(content.trim());
        comment.setCreateDate(LocalDateTime.now());
        comment.setPost(post);
        this.commentRepository.save(comment);
    }

    public void edit(Post post, Integer id, String content){
        Comment comment = this.getComment(id);
        comment.setContent(content.trim());
        comment.setPost(post);
        this.commentRepository.save(comment);
    }

    public void delete(Integer id){
        Comment comment = this.getComment(id);
        this.commentRepository.delete(comment);
    }
}