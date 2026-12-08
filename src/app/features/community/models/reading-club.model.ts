export interface ReadingClubMember {
  displayName: string;
  currentPage: number | null;
  sharingProgress: boolean;
  me: boolean;
}

export interface ReadingClubMessage {
  id: string;
  authorName: string;
  pageNumber: number;
  content: string;
  createdAt: string;
}

export interface ReadingClub {
  id: string;
  inviteCode: string;
  name: string;
  bookTitle: string;
  bookAuthor: string;
  totalPages: number;
  finishBy: string;
  myCurrentPage: number;
  pagesPerWeekToFinish: number;
  owner: boolean;
  memberCount: number;
  members: ReadingClubMember[];
  messages: ReadingClubMessage[];
}

export interface CreateReadingClub {
  name: string;
  bookTitle: string;
  bookAuthor: string;
  totalPages: number;
  finishBy: string;
}
