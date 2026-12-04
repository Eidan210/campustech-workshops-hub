---
name: "CampusTech Hub"
description: "Laboratorio vivo light-mode design system anchored on deep campus teal (#0F766E), cobalt gradients (#0284C7), amber urgency (#F59E0B), soft layered shadows, and 16px card corners."
---

## Overview

CampusTech Hub es una plataforma universitaria de talleres tecnológicos bajo el concepto **"Laboratorio vivo"**: un espacio luminoso, energético y memorable donde el estudiante siente que la tecnología está en movimiento y puede encontrar un taller e inscribirse en pocos segundos. Superficies blancas puras (`#FFFFFF`) flotan sobre un lienzo técnico sutil (`#F7FAF8`) con cuadrícula fina y mallas de degradado suaves, combinando bordes de 1px, esquinas de 16px y sombras suaves en capas. El teal principal (`#0F766E`) se proyecta en degradados hacia cobalto (`#0284C7`), reservando el ámbar (`#F59E0B`) exclusivamente para señales de urgencia (*"Últimos cupos"*).

## Colors

La paleta conserva **Campus Teal** (`#0F766E`) como color principal, proyectado hacia **Sky Cobalt** (`#0284C7`) en degradados de botones, portadas y paneles hero, y **Urgency Amber** (`#F59E0B`) exclusivamente cuando quedan pocos cupos (≤20%). Cada categoría de taller tiene un color e ícono propios para escaneo inmediato.

- **Primary (`#0F766E` → `#0284C7`):** CTAs principales con degradado, pestaña activa tipo píldora, panel inmersivo del login y barras de cupos saludables.
- **Urgency Amber (`#F59E0B`):** Reservado estrictamente para alertas de *"Últimos cupos"* y barras de ocupación ≥80%.
- **Surface & Canvas:** Blanco puro (`#FFFFFF`) en tarjetas y modales con sombras suaves en capas sobre fondo técnico `#F7FAF8` y navbar translúcido.

```yaml
colors:
  primary: "#0F766E"
  on-primary: "#FFFFFF"
  primary-dark: "#0B4F4A"
  on-primary-dark: "#FFFFFF"
  primary-deep: "#073B3A"
  on-primary-deep: "#FFFFFF"
  primary-container: "#CCFBF1"
  on-primary-container: "#003733"
  secondary: "#466460"
  on-secondary: "#FFFFFF"
  secondary-container: "#E8F3F0"
  on-secondary-container: "#173532"
  tertiary: "#0284C7"
  on-tertiary: "#131313"
  tertiary-deep: "#0C4A6E"
  on-tertiary-deep: "#FFFFFF"
  tertiary-container: "#E0F2FE"
  on-tertiary-container: "#075985"
  amber: "#F59E0B"
  on-amber: "#181C1C"
  success: "#15803D"
  on-success: "#FFFFFF"
  success-container: "#DCFCE7"
  on-success-container: "#166534"
  warning: "#B45309"
  on-warning: "#FFFFFF"
  warning-container: "#FEF3C7"
  on-warning-container: "#92400E"
  error: "#B91C1C"
  on-error: "#FFFFFF"
  error-container: "#FEE2E2"
  on-error-container: "#991B1B"
  neutral-container: "#E5E9E7"
  on-neutral-container: "#3E4947"
  background: "#F7FAF8"
  on-background: "#181C1C"
  surface: "#FFFFFF"
  on-surface: "#181C1C"
  surface-container-low: "#F1F4F3"
  surface-container: "#EBEFED"
  surface-container-high: "#E0E3E1"
  on-surface-variant: "#434847"
  outline: "#6E7977"
  outline-variant: "#CBD5E1"
```

## Typography

A high-clarity technical pairing: **Geist** brings crisp neo-grotesque authority to large display headlines (`48–56px`), card titles, and navigation labels; **Outfit** delivers friendly, legible geometric proportions for body copy, form labels, and descriptions; **Geist Mono** renders workshop capacity counts (`3/20 cupos`), timestamps, and numeric indicators with tabular alignment.

```yaml
typography:
  display-lg:
    fontFamily: "Geist"
    fontSize: 52px
    fontWeight: 700
    lineHeight: 58px
    letterSpacing: -1.25px
  display-lg-mobile:
    fontFamily: "Geist"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.75px
  headline-lg:
    fontFamily: "Geist"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-md:
    fontFamily: "Geist"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.25px
  title-lg:
    fontFamily: "Geist"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: -0.15px
  title-md:
    fontFamily: "Geist"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Outfit"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Outfit"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Outfit"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Outfit"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.25px
  mono-sm:
    fontFamily: "Geist Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

Desktop views use a **Fixed-Max-Width Grid** (`max-w-[1200px]` centered) with `24px`–`32px` page margins, collapsing cleanly to a single-column fluid grid on mobile (`16px` margins). An 8px base rhythm (`4px` micro-step) governs all padding and gaps: `24px` card padding, `24px` grid gaps, and `16px` form field gaps.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  gutter-2xl: 32px
  section: 48px
```

## Elevation & Depth

**Capas luminosas con sombras suaves.** Las tarjetas y paneles combinan bordes finos de `1px` (`outline-variant` `#CBD5E1`) con sombras suaves en capas tintadas de teal/slate (`shadow-sm` en reposo, `shadow-lg` en hover y hero), flotando sobre un fondo técnico con cuadrícula sutil y mallas de degradado. El navbar superior es translúcido (`bg-surface/90 backdrop-blur-md`) para dar sensación de profundidad al hacer scroll.

## Shapes

Esquinas generosas y modernas: `16px` (`rounded-lg`) para tarjetas, hero, paneles y modales; `12px` (`rounded`) para botones, inputs de 48px y bloques de fecha; `6px` (`rounded-sm`) para barras de progreso; y `9999px` (`rounded-full`) para píldoras de estado, chips de categoría y pestaña activa.

```yaml
rounded:
  sm: 6px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp and immediate: button and border color transitions complete in `150ms`, card hover lifts take `200ms`, and modal/toast entrances decelerate smoothly in `220ms`. All animations respect `prefers-reduced-motion` and animate only `transform`, `opacity`, and color.

```yaml
motion:
  state-change:
    duration: 150ms
    delay: 0ms
    timingFunction: ease-out
  card-hover:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Tone:** Clear, welcoming, and academic-technical in **Spanish** (e.g., *"Explora los talleres disponibles e inscríbete antes de que se agoten los cupos"*).
- **Capitalisation:** Sentence case for headings, buttons, tabs, and badges (*"Mis inscripciones"*, *"Ver detalle"*, *"Inscribirme"*).
- **Terminology:** Consistent domain terms: *Taller* (not curso/evento), *Mentor* (not instructor), *Cupos* (not plazas/asientos), *Participante* / *Administrador* for roles.
- **Data Formatting:** Dates in Spanish locale (`14 oct 2026, 10:00`), capacities in tabular mono (`14 de 20 cupos disponibles`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
