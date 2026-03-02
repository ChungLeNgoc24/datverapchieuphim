import React from 'react';

const MovieInfo = ({ movie }) => {
  return (
    <div className="flex flex-col md:flex-row items-center gap-4">
      <img src={movie.posterUrl} alt={movie.name} className="w-64 h-auto rounded" />
      <div>
        <h1 className="text-3xl font-bold mb-2">{movie.name}</h1>
        <p><strong>Duration:</strong> {movie.duration} minutes</p>
        <p><strong>Release Date:</strong> {new Date(movie.releaseDate).toLocaleDateString()}</p>
        <p className="mt-4">{movie.description}</p>
        {movie.trailerUrl && (
          <div className="mt-4">
            <iframe
              width="560"
              height="315"
              src={movie.trailerUrl}
              title="YouTube trailer"
              frameBorder="0"
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen
            ></iframe>
          </div>
        )}
      </div>
    </div>
  );
};

export default MovieInfo;