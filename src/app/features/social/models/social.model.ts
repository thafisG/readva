export interface SocialUser {
  id: string;
  username: string;
  displayName: string;
  following: boolean;
  followers: number;
  followingCount: number;
}

export interface SocialComment {
  id: string;
  authorName: string;
  username: string;
  content: string;
  createdAt: string;
}

export interface SocialPost {
  id: string;
  authorId: string;
  username: string;
  authorName: string;
  bookTitle: string;
  bookAuthor: string;
  pagesRead: number;
  minutesRead: number;
  note: string | null;
  occurredOn: string;
  createdAt: string;
  likes: number;
  likedByMe: boolean;
  comments: SocialComment[];
}

export interface WeeklyBookRecommendation {
  title: string;
  author: string;
  readersThisWeek: number;
  likes: number;
}
