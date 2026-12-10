// RatingStars.jsx – shows a star rating like ★★★★½ 4.6 (1,284).
// Props:
//   rating      – a number from 0 to 5
//   reviewCount – optional number of reviews
import { FaStar, FaStarHalfAlt, FaRegStar } from 'react-icons/fa';
import './RatingStars.css';

function RatingStars({ rating, reviewCount }) {
  // Build an array of 5 star icons: full, half or empty.
  const stars = [];
  for (let i = 1; i <= 5; i++) {
    if (rating >= i) stars.push(<FaStar key={i} />);
    else if (rating >= i - 0.5) stars.push(<FaStarHalfAlt key={i} />);
    else stars.push(<FaRegStar key={i} />);
  }

  return (
    <div className="rating" aria-label={`Rated ${rating} out of 5`}>
      <span className="rating__stars" aria-hidden="true">
        {stars}
      </span>
      <span className="rating__value">{rating.toFixed(1)}</span>
      {reviewCount !== undefined && (
        <span className="rating__count">({reviewCount.toLocaleString('en-IN')})</span>
      )}
    </div>
  );
}

export default RatingStars;
