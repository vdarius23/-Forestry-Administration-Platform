import "@testing-library/jest-dom/vitest";
import { afterEach, beforeEach } from "vitest";
import { cleanup } from "@testing-library/react";
import { resetInMemoryAppData } from "../data/inMemoryApp";
import { clearActivityCookies } from "../utils/activityCookies";
import {
  clearStoredNotice,
  clearStoredSession,
} from "../utils/storage";

beforeEach(() => {
  resetInMemoryAppData();
  clearStoredSession();
  clearStoredNotice();
  clearActivityCookies();
  if (typeof window !== "undefined" && window.sessionStorage) {
    window.sessionStorage.clear();
  }
});

afterEach(() => {
  cleanup();
});
