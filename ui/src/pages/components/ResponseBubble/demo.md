# Markdown渲染效果演示

这是一个展示AI响应Markdown渲染效果的演示文档。

## 🎯 基础文本格式

这是一个普通段落，包含**粗体文本**、*斜体文本*和~~删除线文本~~。

你也可以使用`内联代码`来突出显示代码片段。

## 📝 列表功能

### 无序列表
- 第一项
- 第二项
  - 嵌套项目
  - 另一个嵌套项目
- 第三项

### 有序列表
1. 第一步
2. 第二步
3. 第三步

### 任务列表
- [x] 已完成的任务
- [ ] 待完成的任务
- [x] 另一个已完成的任务

## 💻 代码块

### JavaScript代码
```javascript
function greet(name) {
  console.log(`Hello, ${name}!`);
  return `Welcome to our application, ${name}`;
}

// 调用函数
const message = greet("World");
console.log(message);
```

### Python代码
```python
def calculate_fibonacci(n):
    """计算斐波那契数列的第n项"""
    if n <= 1:
        return n
    return calculate_fibonacci(n-1) + calculate_fibonacci(n-2)

# 计算前10项
for i in range(10):
    print(f"F({i}) = {calculate_fibonacci(i)}")
```

### SQL查询
```sql
SELECT 
    u.name,
    u.email,
    COUNT(o.id) as order_count,
    SUM(o.total) as total_spent
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
WHERE u.created_at >= '2024-01-01'
GROUP BY u.id, u.name, u.email
ORDER BY total_spent DESC
LIMIT 10;
```

## 📊 表格

| 功能 | 状态 | 优先级 | 负责人 |
|------|------|--------|--------|
| 代码高亮 | ✅ 完成 | 高 | 开发团队 |
| 表格渲染 | ✅ 完成 | 中 | UI团队 |
| 数学公式 | 🚧 进行中 | 低 | 算法团队 |
| 图片预览 | ✅ 完成 | 中 | 前端团队 |

## 💬 引用块

> 这是一个引用块的示例。
> 
> 引用块可以包含多行文本，并且支持**格式化**。
> 
> — 某位智者

## 🔗 链接

这里有一些有用的链接：
- [GitHub](https://github.com)
- [React文档](https://reactjs.org)
- [Ant Design](https://ant.design)

## 📷 图片

![示例图片](https://via.placeholder.com/400x200/4CAF50/FFFFFF?text=Markdown+Image)

## 🎨 其他功能

### 分割线

---

### 键盘按键

按 <kbd>Ctrl</kbd> + <kbd>C</kbd> 复制文本。

### 高亮文本

这是一段包含==高亮文本==的段落。

## 🧮 数学公式（简化版）

内联公式：E = mc²

块级公式：
```
∫₀^∞ e^(-x²) dx = √π/2
```

## 📋 总结

这个Markdown渲染器支持：

1. ✅ 完整的文本格式化
2. ✅ 多种列表类型
3. ✅ 专业的代码高亮
4. ✅ 响应式表格
5. ✅ 美观的引用块
6. ✅ 智能链接处理
7. ✅ 图片预览功能
8. ✅ 任务列表支持

这为AI响应提供了丰富而专业的展示效果！
