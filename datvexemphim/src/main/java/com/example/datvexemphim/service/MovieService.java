package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.MovieRequest;
import com.example.datvexemphim.entity.*;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private MovieTypeRepository movieTypeRepository;

    @Autowired
    private MovieStudioRepository movieStudioRepository;

    @Autowired
    private ActorRepository actorRepository;

    @Autowired
    private DirectorRepository directorRepository;

    public List<Movie> getAll() {
        return movieRepository.findAllByIsDeleteFalse();
    }

    public Movie getById(Integer id) {
        return movieRepository.findById(id)
                .filter(movie -> !movie.getIsDelete())
                .orElseThrow(() -> new AppException("Phim không tồn tại hoặc đã bị xóa!"));
    }

    @Transactional
    public void create(MovieRequest request) {
        Movie movie = new Movie();
        movie.setIsDelete(false);
        updateMovieData(movie, request);
        movieRepository.save(movie);
    }

    @Transactional
    public void update(Integer id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .filter(m -> !m.getIsDelete())
                .orElseThrow(() -> new AppException("Không tìm thấy phim ID: " + id + " để cập nhật"));

        updateMovieData(movie, request);
        movieRepository.save(movie);
    }

    /**
     * Logic Fix: Xử lý lưu các bảng liên quan dựa trên tên (String) từ React gửi lên
     */
    private void updateMovieData(Movie movie, MovieRequest request) {
        // 1. Thông tin cơ bản
        movie.setName(request.getName());
        movie.setDescription(request.getDescription());
        movie.setImage(request.getImage());
        movie.setLanguage(request.getLanguage());
        movie.setStartDay(request.getStartDay());
        movie.setStatus(request.getStatus());
        movie.setTimeAmount(request.getTimeAmount());
        movie.setTrailer(request.getTrailer());

        // 2. Xử lý Hãng phim (Quan hệ n-1 với bảng movie_studio)
        if (request.getMovieStudioName() != null && !request.getMovieStudioName().isEmpty()) {
            MovieStudio studio = movieStudioRepository.findByName(request.getMovieStudioName())
                    .orElseGet(() -> movieStudioRepository.save(new MovieStudio(request.getMovieStudioName(), false)));
            movie.setMovieStudio(studio);
        }

        // 3. Xử lý Thể loại (Quan hệ n-n với bảng movie_type qua movie_and_type)
        if (request.getTypeNames() != null) {
            Set<MovieType> types = request.getTypeNames().stream()
                    .map(name -> movieTypeRepository.findByName(name)
                            .orElseGet(() -> movieTypeRepository.save(new MovieType(name, false))))
                    .collect(Collectors.toSet());
            movie.setMovieTypes(types);
        }

        // 4. Xử lý Diễn viên (Quan hệ n-n với bảng actor qua movie_actor)
        if (request.getActorNames() != null) {
            Set<Actor> actors = request.getActorNames().stream()
                    .map(name -> actorRepository.findByName(name)
                            .orElseGet(() -> actorRepository.save(new Actor(name, false))))
                    .collect(Collectors.toSet());
            movie.setActors(actors);
        }

        // 5. Xử lý Đạo diễn (Quan hệ n-n với bảng director qua movie_director)
        if (request.getDirectorNames() != null) {
            Set<Director> directors = request.getDirectorNames().stream()
                    .map(name -> directorRepository.findByName(name)
                            .orElseGet(() -> directorRepository.save(new Director(name, false))))
                    .collect(Collectors.toSet());
            movie.setDirectors(directors);
        }
    }

    @Transactional
    public void delete(Integer id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new AppException("Phim không tồn tại để xóa"));
        movie.setIsDelete(true);
        movieRepository.save(movie);
    }
}