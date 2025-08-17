import React, { useState } from "react";
import { Image, Modal } from "antd";
import { EyeOutlined, DownloadOutlined } from "@ant-design/icons";

interface EnhancedImageProps {
  src?: string;
  alt?: string;
  styles: Record<string, string>;
}

const EnhancedImage: React.FC<EnhancedImageProps> = ({ src, alt, styles }) => {
  const [previewVisible, setPreviewVisible] = useState(false);

  const handleDownload = () => {
    if (src) {
      const link = document.createElement('a');
      link.href = src;
      link.download = alt || 'image';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    }
  };

  if (!src) {
    return null;
  }

  return (
    <div className={styles.imageContainer}>
      <div className={styles.imageWrapper}>
        <Image
          src={src}
          alt={alt}
          className={styles.image}
          preview={{
            mask: (
              <div className={styles.imageMask}>
                <EyeOutlined />
                <span>预览</span>
              </div>
            ),
          }}
          fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxN"
        />
      </div>
      {alt && (
        <div className={styles.imageCaption}>
          {alt}
        </div>
      )}
    </div>
  );
};

export default EnhancedImage;
