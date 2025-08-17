import React from "react";

interface EnhancedListProps {
  children: React.ReactNode;
  ordered?: boolean;
  styles: Record<string, string>;
}

const EnhancedList: React.FC<EnhancedListProps> = ({ children, ordered = false, styles }) => {
  const Tag = ordered ? 'ol' : 'ul';
  const className = ordered ? styles.orderedList : styles.unorderedList;
  
  return (
    <Tag className={className}>
      {children}
    </Tag>
  );
};

interface EnhancedListItemProps {
  children: React.ReactNode;
  styles: Record<string, string>;
  isTaskList?: boolean;
  checked?: boolean;
}

const EnhancedListItem: React.FC<EnhancedListItemProps> = ({ 
  children, 
  styles, 
  isTaskList = false, 
  checked = false 
}) => {
  if (isTaskList) {
    return (
      <li 
        className={styles.taskListItem}
        data-checked={checked}
      >
        {children}
      </li>
    );
  }
  
  return (
    <li className={styles.listItem}>
      {children}
    </li>
  );
};

export { EnhancedList, EnhancedListItem };
