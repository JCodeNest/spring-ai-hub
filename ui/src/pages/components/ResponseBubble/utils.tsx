import React from "react";
import CodeBlock from "./components/CodeBlock";
import EnhancedTable from "./components/EnhancedTable";
import EnhancedImage from "./components/EnhancedImage";
import EnhancedBlockquote from "./components/EnhancedBlockquote";
import EnhancedLink from "./components/EnhancedLink";
import MathRenderer from "./components/MathRenderer";
import { EnhancedList, EnhancedListItem } from "./components/EnhancedList";

export const getMarkdownRenderConfig = (styles: Record<string, string>) => {
  return {
    // 标题组件
    h1: ({ children }) => (
      <h1 className={styles.heading1}>{children}</h1>
    ),
    h2: ({ children }) => (
      <h2 className={styles.heading2}>{children}</h2>
    ),
    h3: ({ children }) => (
      <h3 className={styles.heading3}>{children}</h3>
    ),
    h4: ({ children }) => (
      <h4 className={styles.heading4}>{children}</h4>
    ),
    h5: ({ children }) => (
      <h5 className={styles.heading5}>{children}</h5>
    ),
    h6: ({ children }) => (
      <h6 className={styles.heading6}>{children}</h6>
    ),

    // 段落
    p: ({ children }) => (
      <p className={styles.paragraph}>{children}</p>
    ),

    // 代码块和内联代码
    code: ({ children, className, ...props }) => (
      <CodeBlock
        className={className}
        styles={styles}
        {...props}
      >
        {String(children).replace(/\n$/, '')}
      </CodeBlock>
    ),

    pre: ({ children }) => (
      <div className={styles.preWrapper}>{children}</div>
    ),

    // 引用块
    blockquote: ({ children }) => (
      <EnhancedBlockquote styles={styles}>{children}</EnhancedBlockquote>
    ),

    // 列表
    ul: ({ children }) => (
      <EnhancedList styles={styles} ordered={false}>{children}</EnhancedList>
    ),
    ol: ({ children }) => (
      <EnhancedList styles={styles} ordered={true}>{children}</EnhancedList>
    ),
    li: ({ children, ...props }) => {
      // 检查是否是任务列表项
      const isTaskList = React.Children.toArray(children).some(child =>
        React.isValidElement(child) &&
        child.type === 'input' &&
        child.props.type === 'checkbox'
      );

      if (isTaskList) {
        const checkbox = React.Children.toArray(children).find(child =>
          React.isValidElement(child) &&
          child.type === 'input' &&
          child.props.type === 'checkbox'
        ) as React.ReactElement;

        const otherChildren = React.Children.toArray(children).filter(child =>
          !(React.isValidElement(child) &&
            child.type === 'input' &&
            child.props.type === 'checkbox')
        );

        return (
          <li
            className={styles.taskListItem}
            data-checked={checkbox?.props.checked || false}
            {...props}
          >
            {otherChildren}
          </li>
        );
      }

      return (
        <li className={styles.listItem} {...props}>{children}</li>
      );
    },

    // 链接
    a: ({ children, href }) => (
      <EnhancedLink href={href} styles={styles}>
        {children}
      </EnhancedLink>
    ),

    // 强调
    strong: ({ children }) => (
      <strong className={styles.strong}>{children}</strong>
    ),
    em: ({ children }) => (
      <em className={styles.emphasis}>{children}</em>
    ),

    // 删除线
    del: ({ children }) => (
      <del className={styles.strikethrough}>{children}</del>
    ),

    // 表格
    table: ({ children }) => (
      <EnhancedTable styles={styles}>{children}</EnhancedTable>
    ),
    thead: ({ children }) => (
      <thead className={styles.tableHead}>{children}</thead>
    ),
    tbody: ({ children }) => (
      <tbody className={styles.tableBody}>{children}</tbody>
    ),
    tr: ({ children }) => (
      <tr className={styles.tableRow}>{children}</tr>
    ),
    th: ({ children }) => (
      <th className={styles.tableHeader}>{children}</th>
    ),
    td: ({ children }) => (
      <td className={styles.tableCell}>{children}</td>
    ),

    // 分割线
    hr: () => <hr className={styles.horizontalRule} />,

    // 图片
    img: ({ src, alt }) => (
      <EnhancedImage src={src} alt={alt} styles={styles} />
    ),

    // 数学公式
    math: ({ children }) => (
      <MathRenderer styles={styles} displayMode={false}>
        {String(children)}
      </MathRenderer>
    ),

    // 任务列表项
    input: ({ type, checked, ...props }) => {
      if (type === 'checkbox') {
        return (
          <input
            type="checkbox"
            checked={checked}
            readOnly
            style={{ display: 'none' }}
            {...props}
          />
        );
      }
      return <input type={type} {...props} />;
    },

    // 键盘按键
    kbd: ({ children }) => (
      <kbd className={styles.kbd}>{children}</kbd>
    ),

    // 标记/高亮
    mark: ({ children }) => (
      <mark className={styles.mark}>{children}</mark>
    ),

    // 详情/摘要
    details: ({ children, open }) => (
      <details
        className={`${styles.details} ${open ? styles.detailsOpen : ''}`}
        open={open}
      >
        {children}
      </details>
    ),
    summary: ({ children }) => (
      <summary className={styles.summary}>{children}</summary>
    ),

    // 脚注引用
    sup: ({ children }) => (
      <sup className={styles.footnoteRef}>{children}</sup>
    ),

    // 自定义标签
    think: ({ children }) => {
      return children;
    },
    tool: ({ children }) => {
      return <div className={styles.toolTag}>{children}</div>;
    },
  };
};

const THINK_TAG_REGEX = /<think>([\s\S]*?)<\/think>/g;
// 缓存防止重复
const processedContentCache = new Map<string, string>();
// 直接由上游处理，暂时不需要这个方法了
export const getSseTagProcessor = () => {
  let isProcessing = false;

  const sseTagProcessor = (content: string, timestamp: string) => {
    try {
      isProcessing = true;
      const cachedResult = processedContentCache.get(timestamp);
      if (cachedResult) {
        return cachedResult;
      }

      let result = content;

      // 使用split来计数，性能更好
      const openTagCount = result.split("<think>").length - 1;
      const closeTagCount = result.split("</think>").length - 1;

      // 如果标签未配对完成，先保存当前内容并返回原始内容
      if (openTagCount !== closeTagCount) {
        return content;
      }

      const matches = result.matchAll(THINK_TAG_REGEX);

      const thinkContents: string[] = [];
      let lastIndex = 0;
      let processedResult = "";

      for (const match of matches) {
        const [fullMatch, thinkContent] = match;
        processedResult += result.slice(lastIndex, match.index);
        thinkContents.push(thinkContent.trim());
        lastIndex = (match.index || 0) + fullMatch.length;
      }

      // 添加剩余内容
      processedResult += result.slice(lastIndex);

      if (thinkContents.length > 0) {
        const combinedThinkContent = thinkContents.join("\n\n");
        processedResult = `> ${combinedThinkContent}\n\n${processedResult}`;
      }

      processedContentCache.set(timestamp, processedResult);
      return processedResult;
    } catch (err) {
      console.error("Failed to process content:", err);
      return content;
    } finally {
      isProcessing = false;
    }
  };

  return sseTagProcessor;
};
