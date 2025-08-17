import { createStyles } from "antd-style";

export const useStyle = createStyles(({ token }) => ({
  botMessage: {
    fontFamily: token.fontFamily,
    display: "flex",
    flexDirection: "column",
    padding: token.padding,
    marginBottom: token.margin,
    backgroundColor: token.colorBgElevated,
    borderRadius: token.borderRadius,
    width: "calc(100% - 32px)",
    alignSelf: "flex-start",
    marginRight: "auto",
    transition: "all 0.2s ease-out",
    willChange: "transform, height",
    transform: "translateZ(0)",
    backfaceVisibility: "hidden",
  },
  messageSender: {
    fontWeight: "bold",
    marginBottom: token.marginXXS,
  },
  messageText: {
    fontFamily: token.fontFamily,
    fontSize: "15px",
    lineHeight: "1.6",
    color: token.colorText,
    wordBreak: "break-word",
    transition: "all 0.3s ease-out",
    willChange: "contents, height",
    transform: "translateZ(0)",

    // 移除之前的截断样式
    overflow: "visible",
    display: "block",
    textOverflow: "unset",
    whiteSpace: "normal",

    // 响应式设计
    "@media (max-width: 768px)": {
      fontSize: "14px",
      lineHeight: "1.5",
    },

    // 平滑滚动
    scrollBehavior: "smooth",

    // 优化文本渲染
    textRendering: "optimizeLegibility",
    WebkitFontSmoothing: "antialiased",
    MozOsxFontSmoothing: "grayscale",
  },
  messageTime: {
    fontSize: token.fontSizeSM,
    color: token.colorTextSecondary,
    marginTop: token.marginXXS,
    alignSelf: "flex-end",
  },

  // ===== 标题样式 =====
  heading1: {
    fontSize: "28px",
    fontWeight: "700",
    lineHeight: "1.3",
    color: token.colorText,
    margin: "24px 0 16px 0",
    paddingBottom: "8px",
    borderBottom: `2px solid ${token.colorBorderSecondary}`,

    "&:first-child": {
      marginTop: "0",
    },
  },
  heading2: {
    fontSize: "24px",
    fontWeight: "600",
    lineHeight: "1.3",
    color: token.colorText,
    margin: "20px 0 12px 0",
    paddingBottom: "6px",
    borderBottom: `1px solid ${token.colorBorderSecondary}`,

    "&:first-child": {
      marginTop: "0",
    },
  },
  heading3: {
    fontSize: "20px",
    fontWeight: "600",
    lineHeight: "1.4",
    color: token.colorText,
    margin: "16px 0 8px 0",

    "&:first-child": {
      marginTop: "0",
    },
  },
  heading4: {
    fontSize: "18px",
    fontWeight: "600",
    lineHeight: "1.4",
    color: token.colorText,
    margin: "14px 0 6px 0",

    "&:first-child": {
      marginTop: "0",
    },
  },
  heading5: {
    fontSize: "16px",
    fontWeight: "600",
    lineHeight: "1.4",
    color: token.colorText,
    margin: "12px 0 4px 0",

    "&:first-child": {
      marginTop: "0",
    },
  },
  heading6: {
    fontSize: "14px",
    fontWeight: "600",
    lineHeight: "1.4",
    color: token.colorText,
    margin: "10px 0 4px 0",

    "&:first-child": {
      marginTop: "0",
    },
  },

  // ===== 段落样式 =====
  paragraph: {
    fontSize: "15px",
    lineHeight: "1.7",
    color: token.colorText,
    margin: "0 0 12px 0",

    "&:last-child": {
      marginBottom: "0",
    },
  },

  // ===== 代码样式 =====
  codeBlockContainer: {
    position: "relative",
    margin: "16px 0",
    borderRadius: token.borderRadius,
    border: `1px solid ${token.colorBorderSecondary}`,
    overflow: "hidden",
    backgroundColor: token.colorBgContainer,
  },
  codeBlockHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    padding: "8px 12px",
    backgroundColor: token.colorFillQuaternary,
    borderBottom: `1px solid ${token.colorBorderSecondary}`,
    fontSize: "12px",
  },
  codeBlockInfo: {
    display: "flex",
    alignItems: "center",
    gap: "8px",
  },
  codeLanguage: {
    color: token.colorTextSecondary,
    fontWeight: "500",
    textTransform: "uppercase",
    fontSize: "11px",
    letterSpacing: "0.5px",
  },
  codeFilename: {
    color: token.colorText,
    fontSize: "12px",
    fontFamily: token.fontFamilyCode,
    backgroundColor: token.colorBgContainer,
    padding: "2px 6px",
    borderRadius: "4px",
    border: `1px solid ${token.colorBorderSecondary}`,
  },
  codeBlockActions: {
    display: "flex",
    alignItems: "center",
    gap: "4px",
  },
  actionButton: {
    fontSize: "12px",
    height: "24px",
    padding: "0 6px",

    "&:hover": {
      backgroundColor: token.colorBgTextHover,
    },
  },
  copyButton: {
    fontSize: "12px",
    height: "24px",
    padding: "0 8px",

    "&:hover": {
      backgroundColor: token.colorBgTextHover,
    },
  },
  syntaxHighlighter: {
    margin: "0 !important",
    padding: "16px !important",
    backgroundColor: "transparent !important",
    fontSize: "13px !important",
    lineHeight: "1.5 !important",
    fontFamily: `${token.fontFamilyCode} !important`,
    border: "none !important",

    "& code": {
      fontFamily: `${token.fontFamilyCode} !important`,
      backgroundColor: "transparent !important",
      border: "none !important",
    },

    "& pre": {
      backgroundColor: "transparent !important",
      border: "none !important",
      margin: "0 !important",
    },

    "& .token-line": {
      backgroundColor: "transparent !important",
    },

    "& span[style*='background']": {
      backgroundColor: "transparent !important",
    },

    // 确保所有可能的边框都被移除
    "& *": {
      border: "none !important",
    },
  },
  preWrapper: {
    margin: "0",
  },
  codeInline: {
    fontFamily: token.fontFamilyCode,
    fontSize: "13px",
    backgroundColor: token.colorFillQuaternary,
    color: token.colorTextSecondary,
    padding: "2px 6px",
    borderRadius: "4px",
    border: `1px solid ${token.colorBorderSecondary}`,
    wordBreak: "break-word",
  },

  // ===== 引用块样式 =====
  blockquote: {
    margin: "16px 0",
    padding: "16px 20px",
    backgroundColor: token.colorFillQuaternary,
    borderRadius: token.borderRadius,
    border: `1px solid ${token.colorBorderSecondary}`,
    borderLeft: `4px solid ${token.colorPrimary}`,
    position: "relative",
    display: "flex",
    gap: "12px",

    "& p": {
      margin: "0",
    },

    "& p:not(:last-child)": {
      marginBottom: "8px",
    },
  },
  blockquoteIcon: {
    flexShrink: 0,
    color: token.colorPrimary,
    opacity: 0.6,
    marginTop: "2px",
  },
  blockquoteContent: {
    flex: 1,
    color: token.colorText,
    fontStyle: "italic",
    lineHeight: "1.6",
  },

  // ===== 列表样式 =====
  unorderedList: {
    margin: "12px 0",
    paddingLeft: "24px",

    "& ul": {
      margin: "4px 0",
    },
  },
  orderedList: {
    margin: "12px 0",
    paddingLeft: "24px",

    "& ol": {
      margin: "4px 0",
    },
  },
  listItem: {
    margin: "4px 0",
    lineHeight: "1.6",
    color: token.colorText,

    "& p": {
      margin: "0",
      display: "inline",
    },

    "& > ul, & > ol": {
      marginTop: "4px",
    },
  },

  // ===== 链接样式 =====
  link: {
    color: token.colorPrimary,
    textDecoration: "none",
    borderBottom: `1px solid transparent`,
    transition: "all 0.2s ease",
    display: "inline-flex",
    alignItems: "center",
    gap: "2px",

    "&:hover": {
      color: token.colorPrimaryHover,
      borderBottomColor: token.colorPrimaryHover,
      transform: "translateY(-1px)",
    },

    "&:visited": {
      color: token.colorPrimary,
    },

    "&:active": {
      transform: "translateY(0)",
    },
  },
  linkIcon: {
    display: "inline-flex",
    alignItems: "center",
    opacity: 0.7,
    transition: "opacity 0.2s ease",

    "a:hover &": {
      opacity: 1,
    },
  },

  // ===== 强调样式 =====
  strong: {
    fontWeight: "600",
    color: token.colorText,
  },
  emphasis: {
    fontStyle: "italic",
    color: token.colorText,
  },
  strikethrough: {
    textDecoration: "line-through",
    color: token.colorTextTertiary,
  },

  // ===== 表格样式 =====
  tableWrapper: {
    margin: "16px 0",
    borderRadius: token.borderRadius,
    border: `1px solid ${token.colorBorderSecondary}`,
    overflow: "hidden",
  },
  tableHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    padding: "8px 12px",
    backgroundColor: token.colorFillQuaternary,
    borderBottom: `1px solid ${token.colorBorderSecondary}`,
  },
  tableTitle: {
    fontSize: "12px",
    fontWeight: "500",
    color: token.colorTextSecondary,
    textTransform: "uppercase",
    letterSpacing: "0.5px",
  },
  tableToggleButton: {
    fontSize: "12px",
    height: "24px",
    padding: "0 6px",

    "&:hover": {
      backgroundColor: token.colorBgTextHover,
    },
  },
  tableContent: {
    overflowX: "auto",
    maxHeight: "400px",
    overflowY: "auto",
  },
  tableExpanded: {
    [`& .${token.hashId} .tableContent`]: {
      maxHeight: "none",
    },
  },
  table: {
    width: "100%",
    borderCollapse: "collapse",
    fontSize: "14px",
    backgroundColor: token.colorBgContainer,
    minWidth: "600px",
  },
  tableHead: {
    backgroundColor: token.colorFillQuaternary,
  },
  tableBody: {
    backgroundColor: token.colorBgContainer,
  },
  tableRow: {
    borderBottom: `1px solid ${token.colorBorderSecondary}`,

    "&:last-child": {
      borderBottom: "none",
    },

    "&:hover": {
      backgroundColor: token.colorBgTextHover,
    },
  },
  tableHeader: {
    padding: "12px 16px",
    textAlign: "left",
    fontWeight: "600",
    color: token.colorText,
    borderRight: `1px solid ${token.colorBorderSecondary}`,

    "&:last-child": {
      borderRight: "none",
    },
  },
  tableCell: {
    padding: "12px 16px",
    color: token.colorText,
    borderRight: `1px solid ${token.colorBorderSecondary}`,

    "&:last-child": {
      borderRight: "none",
    },
  },

  // ===== 分割线样式 =====
  horizontalRule: {
    margin: "24px 0",
    border: "none",
    height: "1px",
    backgroundColor: token.colorBorderSecondary,
  },

  // ===== 图片样式 =====
  imageContainer: {
    margin: "16px 0",
    textAlign: "center",
  },
  imageWrapper: {
    display: "inline-block",
    position: "relative",
    borderRadius: token.borderRadius,
    overflow: "hidden",
    border: `1px solid ${token.colorBorderSecondary}`,
    boxShadow: token.boxShadowTertiary,
  },
  image: {
    maxWidth: "100%",
    height: "auto",
    display: "block",
  },
  imageMask: {
    display: "flex",
    flexDirection: "column",
    alignItems: "center",
    justifyContent: "center",
    gap: "4px",
    color: "white",
    fontSize: "14px",
  },
  imageCaption: {
    marginTop: "8px",
    fontSize: "13px",
    color: token.colorTextSecondary,
    fontStyle: "italic",
    lineHeight: "1.4",
  },

  // ===== 数学公式样式 =====
  mathInline: {
    display: "inline",
    margin: "0 2px",
  },
  mathBlock: {
    display: "block",
    margin: "16px 0",
    textAlign: "center",
    overflow: "auto",

    "&::-webkit-scrollbar": {
      height: "6px",
    },

    "&::-webkit-scrollbar-track": {
      background: "transparent",
    },

    "&::-webkit-scrollbar-thumb": {
      background: token.colorTextTertiary,
      borderRadius: "3px",
    },
  },

  // ===== 任务列表样式 =====
  taskListItem: {
    listStyle: "none",
    margin: "4px 0",
    position: "relative",
    paddingLeft: "24px",

    "&::before": {
      content: '""',
      position: "absolute",
      left: "0",
      top: "2px",
      width: "16px",
      height: "16px",
      border: `2px solid ${token.colorBorder}`,
      borderRadius: "2px",
      backgroundColor: token.colorBgContainer,
    },

    "&[data-checked='true']::before": {
      backgroundColor: token.colorPrimary,
      borderColor: token.colorPrimary,
      backgroundImage: `url("data:image/svg+xml,%3csvg viewBox='0 0 16 16' fill='white' xmlns='http://www.w3.org/2000/svg'%3e%3cpath d='m13.854 3.646-7.5 7.5a.5.5 0 0 1-.708 0l-3.5-3.5a.5.5 0 1 1 .708-.708L6 10.293l7.146-7.147a.5.5 0 0 1 .708.708z'/%3e%3c/svg%3e")`,
      backgroundSize: "12px",
      backgroundPosition: "center",
      backgroundRepeat: "no-repeat",
    },
  },

  // ===== 脚注样式 =====
  footnoteRef: {
    fontSize: "12px",
    verticalAlign: "super",
    color: token.colorPrimary,
    textDecoration: "none",

    "&:hover": {
      textDecoration: "underline",
    },
  },
  footnoteDefinition: {
    fontSize: "13px",
    color: token.colorTextSecondary,
    borderTop: `1px solid ${token.colorBorderSecondary}`,
    paddingTop: "12px",
    marginTop: "24px",
  },

  // ===== 键盘按键样式 =====
  kbd: {
    display: "inline-block",
    padding: "2px 6px",
    fontSize: "12px",
    lineHeight: "1.4",
    color: token.colorText,
    backgroundColor: token.colorBgContainer,
    border: `1px solid ${token.colorBorder}`,
    borderRadius: "4px",
    boxShadow: `0 1px 0 ${token.colorBorderSecondary}`,
    fontFamily: token.fontFamilyCode,
  },

  // ===== 标记/高亮样式 =====
  mark: {
    backgroundColor: token.colorWarningBg,
    color: token.colorWarningText,
    padding: "1px 2px",
    borderRadius: "2px",
  },

  // ===== 详情/摘要样式 =====
  details: {
    margin: "16px 0",
    border: `1px solid ${token.colorBorderSecondary}`,
    borderRadius: token.borderRadius,
    overflow: "hidden",
  },
  summary: {
    padding: "12px 16px",
    backgroundColor: token.colorFillQuaternary,
    cursor: "pointer",
    fontWeight: "500",
    userSelect: "none",

    "&:hover": {
      backgroundColor: token.colorBgTextHover,
    },

    "&::marker": {
      display: "none",
    },

    "&::-webkit-details-marker": {
      display: "none",
    },

    "&::before": {
      content: '"▶"',
      marginRight: "8px",
      transition: "transform 0.2s ease",
    },
  },
  detailsOpen: {
    "& summary::before": {
      transform: "rotate(90deg)",
    },
  },
  detailsContent: {
    padding: "16px",
    backgroundColor: token.colorBgContainer,
  },

  // ===== Mermaid样式 =====
  mermaidContainer: {
    position: "relative",
    margin: "16px 0",
    borderRadius: token.borderRadius,
    border: `1px solid ${token.colorBorderSecondary}`,
    overflow: "hidden",
    backgroundColor: token.colorBgContainer,
  },
  mermaidHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    padding: "8px 12px",
    backgroundColor: token.colorFillQuaternary,
    borderBottom: `1px solid ${token.colorBorderSecondary}`,
    fontSize: "12px",
  },
  mermaidInfo: {
    display: "flex",
    alignItems: "center",
    gap: "8px",
  },
  mermaidTitle: {
    color: token.colorText,
    fontWeight: "500",
    fontSize: "12px",
  },
  mermaidActions: {
    display: "flex",
    alignItems: "center",
    gap: "4px",
  },
  mermaidContent: {
    padding: "16px",
    textAlign: "center",
    backgroundColor: token.colorBgContainer,

    // 确保在暗色模式下SVG正确显示
    "& svg": {
      maxWidth: "100%",
      height: "auto",
      backgroundColor: "transparent",

      // 修复暗色模式下的文字颜色问题
      "& text": {
        fill: `${token.colorText} !important`,
      },

      // 修复暗色模式下的边框颜色
      "& rect, & path, & line": {
        stroke: `${token.colorBorder} !important`,
      },

      // 修复暗色模式下的背景色
      "& rect[fill='#ffffff'], & rect[fill='white']": {
        fill: `${token.colorBgContainer} !important`,
      },

      // 修复暗色模式下的节点背景
      "& .node rect, & .cluster rect": {
        fill: `${token.colorBgElevated} !important`,
        stroke: `${token.colorBorder} !important`,
      },
    },
  },
  mermaidDiagram: {
    "& svg": {
      maxWidth: "100%",
      height: "auto",
    },
  },
  mermaidCodeContent: {
    backgroundColor: token.colorBgLayout,
  },
  mermaidCode: {
    margin: "0",
    padding: "16px",
    backgroundColor: "transparent",
    fontSize: "13px",
    lineHeight: "1.5",
    fontFamily: token.fontFamilyCode,
    color: token.colorText,
    overflow: "auto",
  },
  errorBadge: {
    backgroundColor: token.colorErrorBg,
    color: token.colorErrorText,
    padding: "2px 6px",
    borderRadius: "4px",
    fontSize: "11px",
    fontWeight: "500",
  },

  // ===== 自定义标签样式 =====
  toolTag: {
    backgroundColor: token.colorBgContainer,
    borderRadius: token.borderRadius,
    borderLeft: `4px solid ${token.colorPrimary}`,
    padding: "12px 16px",
    fontSize: token.fontSizeSM,
    color: token.colorText,
    lineHeight: 1.6,
    position: "relative",
    margin: "12px 0",
    display: "block",

    "&::before": {
      content: '"⚙️"',
      marginRight: "8px",
      fontSize: "14px",
    },
  },
}));
