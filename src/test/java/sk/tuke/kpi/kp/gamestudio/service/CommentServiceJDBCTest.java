package sk.tuke.kpi.kp.gamestudio.service;

import org.junit.Before;
import org.junit.Test;
import sk.tuke.kpi.kp.gamestudio.entity.Comment;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class CommentServiceJDBCTest {
    private CommentService commentService;

    @Before
    public void setUp(){
        commentService = new CommentServiceJDBC();
        commentService.reset();
    }

    @Test
    public void addComment() {
        commentService.reset();
        commentService.addComment(new Comment("Patricia", "pexeso", "hi", new Date()));
        var comments = commentService.getComments("pexeso");
        assertEquals(1, comments.size());
        var comment = comments.getFirst();
        assertEquals("Patricia", comment.player());
        reset();
    }

    @Test
    public void getComments() {
        commentService.reset();
        commentService.addComment(new Comment("Peter", "pexeso", "huh", new Date()));
        commentService.addComment(new Comment("Pavol", "pexeso", "oho", new Date()));
        commentService.addComment(new Comment("Miro", "pexeso", "ee", new Date()));
        commentService.addComment(new Comment("Stano", "pexeso", "nn", new Date()));
        commentService.addComment(new Comment("Adam", "pexeso", "more", new Date()));
        commentService.addComment(new Comment("Patricia", "pexeso", "hi", new Date()));

        var comments = commentService.getComments("pexeso");
        assertEquals(6, comments.size());

        var comment = comments.getFirst();
        assertEquals("Patricia", comment.player());
        assertEquals("pexeso", comment.game());
        assertEquals("hi", comment.comment());
        reset();
    }

    @Test
    public void reset() {
        commentService.reset();
        assertEquals(0, commentService.getComments("pexeso").size());
    }
}