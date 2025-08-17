import React, { useState } from "react";
import { Prism as SyntaxHighlighter } from "react-syntax-highlighter";
import { oneDark, oneLight } from "react-syntax-highlighter/dist/esm/styles/prism";
import { CopyOutlined, CheckOutlined, DownloadOutlined } from "@ant-design/icons";
import { Button, message, Tooltip } from "antd";
import MermaidRenderer from "../MermaidRenderer";
// import { useTheme } from "../../../../hooks/useTheme";

interface CodeBlockProps {
  children: string;
  className?: string;
  styles: Record<string, string>;
  language?: string;
  filename?: string;
  showLineNumbers?: boolean;
}

const CodeBlock: React.FC<CodeBlockProps> = ({ 
  children, 
  className, 
  styles,
  language: propLanguage,
  filename,
  showLineNumbers = true,
  ...props 
}) => {
  // const { actualTheme } = useTheme();
  const actualTheme = 'light'; // 临时使用固定主题
  const [copied, setCopied] = useState(false);
  
  // 从className中提取语言，或使用传入的language
  const match = /language-(\w+)/.exec(className || '');
  const language = propLanguage || (match ? match[1] : '');
  
  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(children);
      setCopied(true);
      message.success('已复制到剪贴板');
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      message.error('复制失败');
    }
  };

  const handleDownload = () => {
    const blob = new Blob([children], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename || `code.${language || 'txt'}`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
    message.success('代码已下载');
  };

  // 如果是mermaid，使用专门的渲染器
  if (language === 'mermaid') {
    return <MermaidRenderer code={children} styles={styles} />;
  }

  // 如果有语言标识，渲染完整的代码块
  if (language) {
    return (
      <div className={styles.codeBlockContainer}>
        <div className={styles.codeBlockHeader}>
          <div className={styles.codeBlockInfo}>
            <span className={styles.codeLanguage}>{language}</span>
            {filename && (
              <span className={styles.codeFilename}>{filename}</span>
            )}
          </div>
          <div className={styles.codeBlockActions}>
            <Tooltip title="下载代码">
              <Button
                type="text"
                size="small"
                icon={<DownloadOutlined />}
                onClick={handleDownload}
                className={styles.actionButton}
              />
            </Tooltip>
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
        <SyntaxHighlighter
          style={actualTheme === 'dark' ? {
            ...oneDark,
            'pre[class*="language-"]': {
              ...oneDark['pre[class*="language-"]'],
              background: 'transparent',
              border: 'none',
            },
            'code[class*="language-"]': {
              ...oneDark['code[class*="language-"]'],
              background: 'transparent',
            }
          } : {
            ...oneLight,
            'pre[class*="language-"]': {
              ...oneLight['pre[class*="language-"]'],
              background: 'transparent',
              border: 'none',
            },
            'code[class*="language-"]': {
              ...oneLight['code[class*="language-"]'],
              background: 'transparent',
            }
          }}
          language={language}
          PreTag="div"
          className={styles.syntaxHighlighter}
          showLineNumbers={showLineNumbers}
          lineNumberStyle={{
            minWidth: '0.8em',
            paddingRight: '1em',
            textAlign: 'right',
            userSelect: 'none',
            color: actualTheme === 'dark' ? '#6e7681' : '#656d76',
            backgroundColor: 'transparent',
          }}
          codeTagProps={{
            style: {
              backgroundColor: 'transparent',
            }
          }}
          customStyle={{
            margin: 0,
            padding: '16px',
            backgroundColor: 'transparent',
            fontSize: '13px',
            lineHeight: '1.5',
            border: 'none',
          }}
          lineProps={{
            style: { backgroundColor: 'transparent' }
          }}
        >
          {children}
        </SyntaxHighlighter>
      </div>
    );
  }

  // 内联代码
  return (
    <code className={styles.codeInline} {...props}>
      {children}
    </code>
  );
};

export default CodeBlock;
