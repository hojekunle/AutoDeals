import { inject, Injectable } from '@angular/core';
import { MatSnackBar, MatSnackBarRef, TextOnlySnackBar } from '@angular/material/snack-bar';

export type ToastTone = 'success' | 'warning' | 'error' | 'info';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly snack = inject(MatSnackBar);

  success(message: string, action = 'OK', duration = 3000): MatSnackBarRef<TextOnlySnackBar> {
    return this.open(message, action, duration, 'success');
  }

  warning(message: string, action = 'Close', duration = 3500): MatSnackBarRef<TextOnlySnackBar> {
    return this.open(message, action, duration, 'warning');
  }

  error(message: string, action = 'Close', duration = 3500): MatSnackBarRef<TextOnlySnackBar> {
    return this.open(message, action, duration, 'error');
  }

  info(message: string, action = 'OK', duration = 3000): MatSnackBarRef<TextOnlySnackBar> {
    return this.open(message, action, duration, 'info');
  }

  private open(
    message: string,
    action: string,
    duration: number,
    tone: ToastTone
  ): MatSnackBarRef<TextOnlySnackBar> {
    return this.snack.open(message, action, {
      duration,
      horizontalPosition: 'end',
      verticalPosition: 'top',
      panelClass: ['ad-toast', `ad-toast-${tone}`],
    });
  }
}
