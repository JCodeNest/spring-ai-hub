import React from "react";

interface EnhancedTableProps {
  children: React.ReactNode;
  styles: Record<string, string>;
}

const EnhancedTable: React.FC<EnhancedTableProps> = ({ children, styles }) => {
  return (
    <div className={styles.tableWrapper}>
      <div className={styles.tableContent}>
        <table className={styles.table}>{children}</table>
      </div>
    </div>
  );
};

export default EnhancedTable;
