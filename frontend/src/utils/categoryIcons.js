// categoryIcons.js
// Maps each category "slug" (its URL-friendly name) to an icon component
// from the react-icons library (Feather icon set: "fi").
// Used by the category grid and by the product image placeholder.
import {
  FiSmartphone,
  FiMonitor,
  FiHeadphones,
  FiWatch,
  FiCamera,
  FiHome,
  FiBox,
} from 'react-icons/fi';

const icons = {
  smartphones: FiSmartphone,
  laptops: FiMonitor,
  audio: FiHeadphones,
  wearables: FiWatch,
  cameras: FiCamera,
  'home-living': FiHome,
};

// If a category has no icon yet, fall back to a generic box icon.
export function getCategoryIcon(slug) {
  return icons[slug] || FiBox;
}
