package com.study.study.comment;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.study.study.post.Post;
import com.study.study.post.PostService;

import lombok.RequiredArgsConstructor;

@RequestMapping("/comment")
@RequiredArgsConstructor
@Controller
public class CommentController {
    private final PostService postService;
    private final CommentService commentService;
    @PostMapping("/create/{id}")
    public String createComment(@PathVariable("id") Integer id, @RequestParam(value="content") String content) {
        try {
            Post post = this.postService.getPost(id);
            this.commentService.create(post, content);
            return "redirect:/post/detail/" + id;
        } catch (Exception e) {
            // 에러 발생 시 로그 출력
            System.err.println("댓글 생성 중 오류 발생: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/post/detail/" + id;
        }
    }

    @PostMapping("/edit/{id}")
    public String editComment(@PathVariable("id") Integer id, @RequestParam(value="content") String content) {
        Comment comment = this.commentService.getComment(id);
        this.commentService.edit(comment.getPost(), id, content);
        return "redirect:/post/detail/" + comment.getPost().getId();
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id){
            Comment comment = this.commentService.getComment(id);
            this.commentService.delete(id);
            return "redirect:/post/detail/" + comment.getPost().getId();
    }
}
