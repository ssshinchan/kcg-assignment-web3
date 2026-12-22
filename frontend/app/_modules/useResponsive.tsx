"use client";

import { useState, useEffect } from "react";

export type Breakpoint = "xs" | "sm" | "md" | "lg" | "xl" | "xxl";

export interface ResponsiveInfo {
  /** Current breakpoint */
  breakpoint: Breakpoint;
  /** Is mobile device (xs or sm) */
  isMobile: boolean;
  /** Is tablet (md) */
  isTablet: boolean;
  /** Is desktop (lg and above) */
  isDesktop: boolean;
  /** Screen width */
  width: number;
  /** Screen height */
  height: number;
}

const breakpoints = {
  xs: 0,
  sm: 576,
  md: 768,
  lg: 992,
  xl: 1200,
  xxl: 1600,
};

/**
 * Hook to get responsive information based on screen size
 */
export function useResponsive(): ResponsiveInfo {
  const [responsive, setResponsive] = useState<ResponsiveInfo>({
    breakpoint: "lg",
    isMobile: false,
    isTablet: false,
    isDesktop: true,
    width: 1200,
    height: 800,
  });

  useEffect(() => {
    // Only run on client side
    if (typeof window === "undefined") return;

    const updateResponsive = () => {
      const width = window.innerWidth;
      const height = window.innerHeight;

      let breakpoint: Breakpoint = "xxl";
      if (width < breakpoints.sm) {
        breakpoint = "xs";
      } else if (width < breakpoints.md) {
        breakpoint = "sm";
      } else if (width < breakpoints.lg) {
        breakpoint = "md";
      } else if (width < breakpoints.xl) {
        breakpoint = "lg";
      } else if (width < breakpoints.xxl) {
        breakpoint = "xl";
      }

      const isMobile = width < breakpoints.md;
      const isTablet = width >= breakpoints.md && width < breakpoints.lg;
      const isDesktop = width >= breakpoints.lg;

      setResponsive({
        breakpoint,
        isMobile,
        isTablet,
        isDesktop,
        width,
        height,
      });
    };

    // Initial update
    updateResponsive();

    // Add resize listener
    window.addEventListener("resize", updateResponsive);

    // Cleanup
    return () => {
      window.removeEventListener("resize", updateResponsive);
    };
  }, []);

  return responsive;
}

/**
 * Helper function to get responsive value based on screen size
 * @param options Object with breakpoint keys and their values
 * @param currentBreakpoint Current breakpoint
 */
export function getResponsiveValue<T>(
  options: Partial<Record<Breakpoint, T>>,
  currentBreakpoint: Breakpoint
): T | undefined {
  // Order of breakpoints from smallest to largest
  const order: Breakpoint[] = ["xs", "sm", "md", "lg", "xl", "xxl"];

  // Find current index
  const currentIndex = order.indexOf(currentBreakpoint);

  // Look for value from current breakpoint down
  for (let i = currentIndex; i >= 0; i--) {
    const bp = order[i];
    if (options[bp] !== undefined) {
      return options[bp];
    }
  }

  // If not found, look from current breakpoint up
  for (let i = currentIndex + 1; i < order.length; i++) {
    const bp = order[i];
    if (options[bp] !== undefined) {
      return options[bp];
    }
  }

  return undefined;
}

/**
 * Column span configuration for responsive grids
 */
export const responsiveColSpan = {
  xs: 24,
  sm: 24,
  md: 12,
  lg: 8,
  xl: 6,
  xxl: 4,
};

/**
 * Table column configuration for responsive tables
 * Use to hide columns on mobile
 */
export function hideOnMobile(isMobile: boolean): object {
  return isMobile ? { hideInTable: true } : {};
}

export default useResponsive;
