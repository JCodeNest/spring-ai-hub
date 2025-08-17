import React from "react";
import { QuoteIcon } from "./QuoteIcon";

interface EnhancedBlockquoteProps {
  children: React.ReactNode;
  styles: Record<string, string>;
}

const EnhancedBlockquote: React.FC<EnhancedBlockquoteProps> = ({ children, styles }) => {
  return (
    <blockquote className={styles.blockquote}>
      <div className={styles.blockquoteIcon}>
        <QuoteIcon />
      </div>
      <div className={styles.blockquoteContent}>
        {children}
      </div>
    </blockquote>
  );
};

export default EnhancedBlockquote;
