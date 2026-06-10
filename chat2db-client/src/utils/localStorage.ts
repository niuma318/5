import { ThemeType, PrimaryColorType, LangType } from '@/constants';
import { ICurWorkspaceParams } from '@/models/workspace';

function parseLocalStorageJson<T>(key: string, fallback: T): T {
  const value = localStorage.getItem(key);
  if (!value) {
    return fallback;
  }

  try {
    return JSON.parse(value) as T;
  } catch {
    localStorage.removeItem(key);
    return fallback;
  }
}

export function getLang(): LangType {
  const lang = localStorage.getItem('lang') as LangType;
  return Object.values(LangType).includes(lang) ? lang : LangType.EN_US;
}

export function setLang(lang: LangType) {
  return localStorage.setItem('lang', lang);
}

export function getTheme(): ThemeType {
  const themeColor = localStorage.getItem('theme') as ThemeType;
  if (Object.values(ThemeType).includes(themeColor)) {
    return themeColor;
  }
  localStorage.setItem('theme', ThemeType.Light);
  // 默认主题色
  return ThemeType.Light;
}

export function setTheme(theme: ThemeType) {
  return localStorage.setItem('theme', theme);
}

export function getPrimaryColor(): PrimaryColorType {
  const primaryColor = localStorage.getItem('primary-color') as PrimaryColorType;
  if (Object.values(PrimaryColorType).includes(primaryColor)) {
    return primaryColor;
  }
  localStorage.setItem('primary-color', PrimaryColorType.Golden_Purple);
  // 默认主题色
  return PrimaryColorType.Golden_Purple;
}

export function setPrimaryColor(primaryColor: PrimaryColorType) {
  return localStorage.setItem('primary-color', primaryColor);
}

export function setCurrentWorkspaceDatabase(value: ICurWorkspaceParams) {
  return localStorage.setItem(`current-workspace-database`, JSON.stringify(value));
}

export function getCurrentWorkspaceDatabase(): ICurWorkspaceParams {
  return parseLocalStorageJson<ICurWorkspaceParams>(`current-workspace-database`, {} as ICurWorkspaceParams);
}

export function getCurConnection(): any | undefined {
  return parseLocalStorageJson<any | undefined>(`cur-connection`, undefined);
}
