# 🎨 Quick Style Reference Guide

## Color Quick Reference

### Use Cases

| Color | Hex Code | When to Use |
|-------|----------|-------------|
| Primary Green | `#2A8C6E` | Brand elements, primary actions, sidebar |
| Accent Yellow | `#F7C04A` | CTA buttons, "Proceed", "Create Order" |
| Success Green | `#22C55E` | Completed status, available tables, success messages |
| Info Blue | `#3B82F6` | Reserved tables, information badges |
| Warning Orange | `#F59E0B` | Pending status, occupied tables, warnings |
| Error Red | `#EF4444` | Cancelled orders, delete actions, errors |
| Background | `#F6F7F4` | Main app background |
| Surface | `#FFFFFF` | Cards, modals, tables |
| Text Primary | `#1F2937` | Main text, headings |
| Text Secondary | `#6B7280` | Labels, subtitles, descriptions |
| Border | `#E5E7EB` | Dividers, input borders |

## Button Classes Quick Guide

### Primary CTA Button
```css
.primary-cta
Background: #F7C04A (Yellow)
Use for: Login, Create Order, Proceed Order, Save
```

### Secondary Button
```css
.secondary-btn
Border: #2A8C6E (Green outline)
Use for: Cancel, Back, Close
```

### Danger Button
```css
.danger-btn
Background: #EF4444 (Red)
Use for: Delete, Remove, Cancel Order
```

### Success Button
```css
.btnre
Background: #22C55E (Green)
Use for: Confirm, Complete, Mark as Done
```

## Status Badge Colors

| Status | Class | Color |
|--------|-------|-------|
| Pending | `.status-pending` | Orange #F59E0B |
| Completed | `.status-completed` | Green #22C55E |
| Cancelled | `.status-cancelled` | Red #EF4444 |
| Active | `.status-active` | Green #22C55E |
| Inactive | `.status-inactive` | Gray #6B7280 |

## Table Status Colors

| Status | Class | Color | Icon |
|--------|-------|-------|------|
| Available | `.table-available` | Green #22C55E | ✓ |
| Occupied | `.table-occupied` | Orange #F59E0B | ⏱ |
| Reserved | `.table-reserved` | Blue #3B82F6 | 🔒 |

## Card Types

### KPI Card
```css
.kpi-card
White background with soft shadow
Use for: Dashboard metrics, statistics
```

### Stat Card (Gradient)
```css
.stat-card-primary   → Green gradient
.stat-card-secondary → Yellow gradient
.stat-card-info      → Blue gradient
Use for: Featured statistics
```

### Menu Card
```css
.menu-card
White with hover effect
Use for: Product items in POS
```

### Product Card
```css
.product-card
White with shadow
Use for: Product display
```

## Typography Classes

| Element | Size | Weight | Use Case |
|---------|------|--------|----------|
| H1 | 24px | 700 | Page titles |
| H2 | 20px | 700 | Section headers |
| Body | 14px | 500 | Normal text |
| Small | 12px | 500 | Labels, captions |
| Button | 14px | 600 | Button text |
| KPI Value | 32-36px | 700 | Large numbers |

## Radius Values

| Size | Value | Use For |
|------|-------|---------|
| Small | 8px | Small buttons, badges |
| Medium | 12px | Buttons, inputs, tabs |
| Large | 16px | Cards, containers |
| XL | 20px | Modals, dialogs |
| Circle | 50% | Avatars, round elements |

## Shadow Presets

```css
/* Card Shadow - Subtle */
-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 12, 0, 0, 2);

/* Hover Shadow - Medium */
-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 16, 0, 0, 4);

/* Modal Shadow - Strong */
-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 32, 0, 0, 8);
```

## Common Patterns

### Hover State
```css
element:hover {
    -fx-background-color: [darken by 6-8%];
    -fx-effect: [enhanced shadow];
}
```

### Focus State
```css
element:focused {
    -fx-border-color: #2A8C6E;
    -fx-border-width: 2px;
    -fx-effect: dropshadow(..., rgba(42,140,110,0.15), ...);
}
```

### Selected State
```css
element:selected {
    -fx-background-color: #2A8C6E;
    -fx-text-fill: #FFFFFF;
}
```

### Disabled State
```css
element:disabled {
    -fx-opacity: 0.4;
    -fx-cursor: default;
}
```

## Badge Patterns

### Popular Badge
```css
.badge-popular
Background: #3B82F6 (Blue)
Text: White
Radius: 12px
```

### Discount Badge
```css
.badge-discount
Background: #EF4444 (Red)
Text: White
Radius: 12px
```

### Role Badge
```css
.user-role
Background: rgba(42, 140, 110, 0.1)
Text: #2A8C6E
Radius: 12px
```

## Layout Spacing

| Space | Value | Use Case |
|-------|-------|----------|
| xs | 8px | Tight spacing |
| sm | 12px | Related elements |
| md | 16px | Standard spacing |
| lg | 20px | Section spacing |
| xl | 24px | Component spacing |
| 2xl | 32px | Large gaps |

## Form Elements

### Input Field
```css
.form-input
Background: #F6F7F4
Border: #E5E7EB
Radius: 12px
Padding: 12px 16px
```

### Label
```css
.form-label
Color: #1F2937
Size: 14px
Weight: 600
```

### Select/Dropdown
```css
.role-selector / .date-selector
Background: #F6F7F4
Border: #E5E7EB
Radius: 12px
```

## Icon Styling

```css
.icon-side-bar    → Sidebar icons (white)
.stat-icon        → Dashboard stat icons
.kpi-icon         → KPI card icons
Size: 20-24px
Style: Rounded, 2px stroke
```

## Common Class Combinations

### Primary Action Button
```css
.login-btn / .primary-cta / .new-order-btn
Background: #F7C04A
Text: #1F2937
Radius: 12px
Shadow: Subtle
```

### Secondary Action
```css
.secondary-button / .create-btn
Background: transparent
Border: #2A8C6E
Radius: 12px
```

### Table Cell
```css
.table-view .table-cell
Text: #1F2937
Padding: 12px 16px
Size: 14px
```

### Modal Container
```css
.dialog-container
Background: #FFFFFF
Radius: 20px
Padding: 32px
Shadow: Strong
```

## Gradient Combinations

```css
/* Primary Green */
linear-gradient(to bottom right, #2A8C6E, #22C55E)

/* Accent Yellow */
linear-gradient(to bottom right, #F7C04A, #F59E0B)

/* Success */
linear-gradient(to bottom right, #22C55E, #16A34A)

/* Info */
linear-gradient(to bottom right, #3B82F6, #2563EB)
```

## Copy This for Quick Styling

### New Button
```css
.your-button {
    -fx-background-color: #F7C04A;
    -fx-background-radius: 12px;
    -fx-text-fill: #1F2937;
    -fx-font-size: 14px;
    -fx-font-weight: 600;
    -fx-padding: 12px 24px;
    -fx-cursor: hand;
}

.your-button:hover {
    -fx-background-color: #E5AD3A;
}
```

### New Card
```css
.your-card {
    -fx-background-color: #FFFFFF;
    -fx-background-radius: 16px;
    -fx-padding: 24px;
    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 12, 0, 0, 2);
}

.your-card:hover {
    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 16, 0, 0, 4);
}
```

### New Input
```css
.your-input {
    -fx-background-color: #F6F7F4;
    -fx-border-color: #E5E7EB;
    -fx-border-width: 1px;
    -fx-border-radius: 12px;
    -fx-background-radius: 12px;
    -fx-padding: 12px 16px;
    -fx-font-size: 14px;
}

.your-input:focused {
    -fx-border-color: #2A8C6E;
    -fx-border-width: 2px;
}
```

---

**Pro Tip:** Always use consistent spacing (multiples of 4), stick to the color palette, and maintain the border radius scale for a cohesive look!
