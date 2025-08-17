import React from "react";

interface MathRendererProps {
  children: string;
  displayMode?: boolean;
  styles: Record<string, string>;
}

const MathRenderer: React.FC<MathRendererProps> = ({
  children,
  displayMode = false,
  styles
}) => {
  const className = displayMode ? styles.mathBlock : styles.mathInline;

  // 简化版本，直接显示文本，不使用katex渲染
  return (
    <span className={className}>
      {children}
    </span>
  );
};

export default MathRenderer;
