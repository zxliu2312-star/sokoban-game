// 用户相关类型
export interface User {
  id: number;
  username: string;
  createdAt: string;
  lastLoginAt: string;
  totalGamesPlayed: number;
  bestScore: number;
}

// 游戏记录类型
export interface GameRecord {
  id: number;
  user: User;
  level: number;
  mode: string;
  moves: number;
  timeSpent: number;
  completed: boolean;
  playedAt: string;
}

// 游戏模式类型
export interface GameMode {
  id: string;
  name: string;
  description: string;
}

// 关卡数据类型
export interface LevelData {
  map: number[][];
  playerX: number;
  playerY: number;
  boxes: Array<{x: number, y: number}>;
  targets: Array<{x: number, y: number}>;
}

// API 响应类型 - 修复这里
export interface ApiResponse<T = any> {
  success: boolean;
  message?: string;
  data?: T;
  user?: User;
  gameRecord?: GameRecord;
  leaderboard?: GameRecord[];
}

// 登录响应类型
export interface LoginResponse extends ApiResponse {
  user: User;
}

// 游戏记录响应类型
export interface GameRecordResponse extends ApiResponse {
  gameRecord: GameRecord;
}

// 排行榜响应类型
export interface LeaderboardResponse extends ApiResponse {
  leaderboard: GameRecord[];
}
