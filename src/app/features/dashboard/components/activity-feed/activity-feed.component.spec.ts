import { TestBed } from '@angular/core/testing';
import type { ReadingActivity } from '../../../../core/models/activity.model';
import { ActivityFeedComponent } from './activity-feed.component';

const activity: ReadingActivity = {
  id: 'activity-1',
  userId: 'reader@example.com',
  userName: 'Reader',
  userAvatar: 'reader.png',
  actionType: 'progress',
  bookId: 'book-1',
  bookTitle: 'Livro',
  bookAuthor: 'Autor',
  detail: 'Leu mais 10 páginas',
  timestamp: 'agora',
  likes: 0,
  commentsCount: 0,
  hasLiked: false,
  isOwner: true,
};

describe('ActivityFeedComponent', () => {
  it('emits edit intent without mutating the reading record', () => {
    const fixture = TestBed.createComponent(ActivityFeedComponent);
    fixture.componentRef.setInput('ownActivities', [activity]);
    const edit = vi.fn();
    fixture.componentInstance.editRequested.subscribe(edit);
    fixture.detectChanges();

    const editButton = fixture.nativeElement.querySelector('.edit-btn') as HTMLButtonElement;
    editButton.click();

    expect(edit).toHaveBeenCalledWith(activity);
    expect(activity.bookTitle).toBe('Livro');
  });
});
