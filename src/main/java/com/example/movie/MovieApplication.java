package com.example.movie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate; // JDBC 도구 추가!
import java.util.List;

@SpringBootApplication
public class MovieApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }
}

// 1. 영화 데이터를 나타내는 클래스
class Movie {
    private Long id;
    private String title;
    private String genre;
    private Double rating;
    private String summary;
    private String director;

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public Double getRating() { return rating; }
    public String getSummary() { return summary; }
    
    // Setter도 추가해두는 게 좋아 (DB 데이터를 담을 때 필요하거든)
    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setRating(Double rating) { this.rating = rating; }
    public void setSummary(String summary) { this.summary = summary; }
}

// 2. 댓글 데이터를 담는 상자 (중복 제거 완료!)
class Comment {
    private Long movieId;
    private String userName;
    private String content;
    private Double rating;

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}

// 3. 실제 마법을 부리는 컨트롤러 (이게 핵심이야!)
@RestController
class MovieController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 영화 목록 가져오기 (기존 기능)
    @GetMapping("/api/movies")
    public List<Movie> getMovies(@RequestParam String genre) {
        String sql = "SELECT * FROM movies WHERE genre = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Movie movie = new Movie();
            movie.setId(rs.getLong("id"));
            movie.setTitle(rs.getString("title"));
            movie.setGenre(rs.getString("genre"));
            movie.setRating(rs.getDouble("rating"));
            movie.setSummary(rs.getString("summary"));
	    movie.setDirector(rs.getString("director"));
            return movie;
        }, genre);
    }
    // 특정 영화의 모든 댓글 가져오기
    @GetMapping("/api/comments")
    public List<Comment> getComments(@RequestParam Long movieId) {
        String sql = "SELECT * FROM comments WHERE movie_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Comment comment = new Comment();
            comment.setMovieId(rs.getLong("movie_id"));
            comment.setUserName(rs.getString("user_name"));
            comment.setContent(rs.getString("content"));
            comment.setRating(rs.getDouble("rating"));
            return comment;
        }, movieId);
    }
    
    // 영화 신규 등록 API
    @PostMapping("/api/movies")
    public String addMovie(@RequestBody Movie movie) {
        // 안타가 말한 제목, 장르, 감독, 별점, 한줄평을 DB에 집어넣는 주문이야!
        String sql = "INSERT INTO movies (title, genre, director, rating, summary) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, 
            movie.getTitle(), 
            movie.getGenre(), 
            movie.getDirector(), 
            movie.getRating(), 
            movie.getSummary()
        );
        return "새로운 영화가 등록됐어!";
    }

    // ★댓글 등록하기 (새로운 기능!)
    @PostMapping("/api/comments")
    public String addComment(@RequestBody Comment comment) {
        String sql = "INSERT INTO comments (movie_id, user_name, content, rating) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, 
            comment.getMovieId(), 
            comment.getUserName(), 
            comment.getContent(), 
            comment.getRating()
        );
        return "댓글 등록 완료!";
    }
}
