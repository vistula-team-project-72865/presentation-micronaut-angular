import { HttpErrorResponse } from '@angular/common/http';
import { errorMessage, fieldErrors } from './api-errors';
import { genreLabel } from './models';

describe('api-errors', () => {
  it('uses the message from the backend ApiError body (409)', () => {
    const err = new HttpErrorResponse({
      status: 409,
      error: { status: 409, error: 'Conflict', message: "No copies of 'Lalka' are available", fieldErrors: null },
    });
    expect(errorMessage(err)).toBe("No copies of 'Lalka' are available");
    expect(fieldErrors(err)).toEqual({});
  });

  it('returns field errors of a 400 response', () => {
    const err = new HttpErrorResponse({
      status: 400,
      error: { status: 400, message: 'Validation failed', fieldErrors: { title: 'title is required' } },
    });
    expect(fieldErrors(err)).toEqual({ title: 'title is required' });
  });

  it('explains when the backend cannot be reached (status 0)', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('Cannot reach the backend');
  });

  it('formats genre names for the UI', () => {
    expect(genreLabel('SCIENCE_FICTION')).toBe('Science fiction');
    expect(genreLabel('NOVEL')).toBe('Novel');
  });
});
