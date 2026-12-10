import { useState } from 'react';
import { getCategoryIcon } from '../../../utils/categoryIcons';
import './ProductImage.css';

function ProductImage({ src, alt, category, size = 'md' }) {

  const [failedSrc, setFailedSrc] = useState(null);

  const Icon = getCategoryIcon(category);

  if (!src || failedSrc === src) {
    return (
      <div
        className={`product-image product-image--placeholder product-image--${size}`}
        role="img"
        aria-label={alt}
      >
        <span className="product-image__glow" />
        <Icon className="product-image__icon" />
      </div>
    );
  }

  return (
    <div className={`product-image product-image--${size}`}>
      <img
        src={src}
        alt={alt}
        loading="lazy"
        decoding="async"
        onError={() => setFailedSrc(src)}
      />
    </div>
  );
}

export default ProductImage;