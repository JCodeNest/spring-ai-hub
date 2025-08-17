import React, { useEffect, useRef, useState } from "react";
import { Button, Tooltip, theme, message } from "antd";
import { EyeOutlined, CodeOutlined, CopyOutlined, CheckOutlined } from "@ant-design/icons";
import mermaid from "mermaid";

interface MermaidRendererProps {
  code: string;
  styles: Record<string, string>;
}

const MermaidRenderer: React.FC<MermaidRendererProps> = ({ code, styles }) => {
  const { token } = theme.useToken();
  const [isRendered, setIsRendered] = useState(true);
  const [copied, setCopied] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const mermaidRef = useRef<HTMLDivElement>(null);
  const [svgContent, setSvgContent] = useState<string>("");

  // 检测当前主题
  const isDarkMode = token.colorBgBase === '#000000' ||
                     token.colorBgBase === '#141414' ||
                     token.colorBgContainer === '#141414';

  useEffect(() => {
    // 初始化mermaid，根据主题选择合适的配置
    mermaid.initialize({
      startOnLoad: false,
      theme: isDarkMode ? 'dark' : 'default',
      securityLevel: 'loose',
      fontFamily: 'Arial, sans-serif',
      themeVariables: isDarkMode ? {
        primaryColor: '#bb86fc',
        primaryTextColor: '#ffffff',
        primaryBorderColor: '#bb86fc',
        lineColor: '#ffffff',
        sectionBkgColor: '#1f1f1f',
        altSectionBkgColor: '#2d2d2d',
        gridColor: '#444444',
        secondaryColor: '#03dac6',
        tertiaryColor: '#cf6679',
        background: '#121212',
        mainBkg: '#1f1f1f',
        secondBkg: '#2d2d2d',
        tertiaryBkg: '#3d3d3d',
      } : {
        primaryColor: '#1976d2',
        primaryTextColor: '#000000',
        primaryBorderColor: '#1976d2',
        lineColor: '#000000',
        sectionBkgColor: '#f5f5f5',
        altSectionBkgColor: '#e0e0e0',
        gridColor: '#cccccc',
        secondaryColor: '#00acc1',
        tertiaryColor: '#f57c00',
      }
    });
  }, [isDarkMode]);

  useEffect(() => {
    if (isRendered && mermaidRef.current) {
      renderMermaid();
    }
  }, [isRendered, code, isDarkMode]);

  const renderMermaid = async () => {
    if (!mermaidRef.current) return;

    try {
      setError(null);
      const id = `mermaid-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
      
      // 验证语法
      const isValid = await mermaid.parse(code);
      if (!isValid) {
        throw new Error('Invalid Mermaid syntax');
      }

      // 渲染图表
      const { svg } = await mermaid.render(id, code);
      setSvgContent(svg);
      mermaidRef.current.innerHTML = svg;
    } catch (err) {
      console.error('Mermaid render error:', err);
      setError(err instanceof Error ? err.message : 'Failed to render diagram');
      setIsRendered(false);
    }
  };

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(code);
      setCopied(true);
      message.success('已复制到剪贴板');
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      console.error('Copy failed:', err);
      message.error('复制失败');
    }
  };

  const toggleView = () => {
    setIsRendered(!isRendered);
    setError(null);
  };

  if (error && !isRendered) {
    // 如果渲染失败，显示源码
    return (
      <div className={styles.codeBlockContainer}>
        <div className={styles.codeBlockHeader}>
          <div className={styles.codeBlockInfo}>
            <span className={styles.codeLanguage}>mermaid</span>
            <span className={styles.errorBadge}>渲染失败</span>
          </div>
          <div className={styles.codeBlockActions}>
            <Tooltip title={copied ? '已复制' : '复制代码'}>
              <Button
                type="text"
                size="small"
                icon={copied ? <CheckOutlined /> : <CopyOutlined />}
                onClick={handleCopy}
                className={styles.copyButton}
              >
                {copied ? '已复制' : '复制'}
              </Button>
            </Tooltip>
          </div>
        </div>
        <pre className={styles.mermaidCode}>
          <code>{code}</code>
        </pre>
      </div>
    );
  }

  return (
    <div className={styles.mermaidContainer}>
      <div className={styles.mermaidHeader}>
        <div className={styles.mermaidInfo}>
          <span className={styles.mermaidTitle}>
            {isRendered ? 'Mermaid 图表' : 'Mermaid 源码'}
          </span>
        </div>
        <div className={styles.mermaidActions}>
          <Tooltip title={isRendered ? '查看源码' : '渲染图表'}>
            <Button
              type="text"
              size="small"
              icon={isRendered ? <CodeOutlined /> : <EyeOutlined />}
              onClick={toggleView}
              className={styles.actionButton}
            >
              {isRendered ? '源码' : '图表'}
            </Button>
          </Tooltip>
          <Tooltip title={copied ? '已复制' : '复制源码'}>
            <Button
              type="text"
              size="small"
              icon={copied ? <CheckOutlined /> : <CopyOutlined />}
              onClick={handleCopy}
              className={styles.copyButton}
            >
              {copied ? '已复制' : '复制'}
            </Button>
          </Tooltip>
        </div>
      </div>
      
      {isRendered ? (
        <div className={styles.mermaidContent}>
          <div 
            ref={mermaidRef} 
            className={styles.mermaidDiagram}
          />
        </div>
      ) : (
        <div className={styles.mermaidCodeContent}>
          <pre className={styles.mermaidCode}>
            <code>{code}</code>
          </pre>
        </div>
      )}
    </div>
  );
};

export default MermaidRenderer;
