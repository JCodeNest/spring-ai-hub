import React, { useState } from "react";
import { Tooltip } from "antd";
import { LinkOutlined, ExternalLinkIcon } from "./LinkIcon";

interface EnhancedLinkProps {
  href?: string;
  children: React.ReactNode;
  styles: Record<string, string>;
}

const EnhancedLink: React.FC<EnhancedLinkProps> = ({ href, children, styles }) => {
  const [isHovered, setIsHovered] = useState(false);

  if (!href) {
    return <span>{children}</span>;
  }

  const isExternal = href.startsWith('http') || href.startsWith('//');
  const isEmail = href.startsWith('mailto:');
  
  const getTooltipContent = () => {
    if (isEmail) {
      return `发送邮件到: ${href.replace('mailto:', '')}`;
    }
    if (isExternal) {
      return `打开外部链接: ${href}`;
    }
    return `跳转到: ${href}`;
  };

  return (
    <Tooltip title={getTooltipContent()} placement="top">
      <a
        href={href}
        className={styles.link}
        target={isExternal ? "_blank" : "_self"}
        rel={isExternal ? "noopener noreferrer" : undefined}
        onMouseEnter={() => setIsHovered(true)}
        onMouseLeave={() => setIsHovered(false)}
      >
        {children}
        {isExternal && (
          <span className={styles.linkIcon}>
            <ExternalLinkIcon />
          </span>
        )}
        {isEmail && (
          <span className={styles.linkIcon}>
            <LinkOutlined />
          </span>
        )}
      </a>
    </Tooltip>
  );
};

export default EnhancedLink;
