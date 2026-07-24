import { Component, inject, OnInit } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatTableModule } from '@angular/material/table';
import { AdminService } from '../../../core/services/admin.service';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [MatTableModule, MatButtonModule, MatChipsModule],
  templateUrl: './admin-users.html',
  styleUrl: './admin-users.scss',
})
export class AdminUsersComponent implements OnInit {
  readonly admin = inject(AdminService);
  readonly columns = ['name', 'email', 'roles', 'status', 'actions'];

  ngOnInit(): void {
    this.admin.loadUsers();
  }

  ban(id: string): void {
    this.admin.banUser(id).subscribe();
  }

  unban(id: string): void {
    this.admin.unbanUser(id).subscribe();
  }
}
