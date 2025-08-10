import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { CommonModule } from '@angular/common';
import { AutorService } from '../../../../services/autor.service';
import { RegisterRequest, UpdateAutorRequest } from '../../../../models/auth.model';
import { Autor } from '../../../../models/autor.model';

export interface DialogData {
  isEdit: boolean;
  autor: Autor | null;
}

@Component({
  selector: 'app-autor-modal',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule
  ],
  templateUrl: './autor-modal.component.html',
  styleUrls: ['./autor-modal.component.css']
})
export class AutorModalComponent implements OnInit {
  autorForm!: FormGroup;
  loading = false;
  error = '';
  isEdit = false;

  constructor(
    private fb: FormBuilder,
    private autorService: AutorService,
    public dialogRef: MatDialogRef<AutorModalComponent>,
    @Inject(MAT_DIALOG_DATA) public data: DialogData
  ) {
    this.isEdit = data.isEdit;
  }

  ngOnInit(): void {
    this.initForm();
    if (this.isEdit && this.data.autor) {
      this.loadAutorData();
    }
  }

  initForm(): void {
    if (this.isEdit) {
      // Formulario para editar (sin campos de autenticación)
      this.autorForm = this.fb.group({
        nombres: ['', [Validators.required, Validators.minLength(2)]],
        apellidos: ['', [Validators.required, Validators.minLength(2)]],
        afiliacion: [''],
        orcid: [''],
        biografia: [''],
        fotoUrl: ['']
      });
    } else {
      // Formulario para crear (con campos de autenticación)
      this.autorForm = this.fb.group({
        nombres: ['', [Validators.required, Validators.minLength(2)]],
        apellidos: ['', [Validators.required, Validators.minLength(2)]],
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        confirmPassword: ['', [Validators.required]],
        afiliacion: [''],
        orcid: [''],
        biografia: [''],
        fotoUrl: ['']
      }, { validators: this.isEdit ? null : this.passwordMatchValidator });
    }
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');
    
    if (password?.value !== confirmPassword?.value) {
      confirmPassword?.setErrors({ mismatch: true });
    } else {
      confirmPassword?.setErrors(null);
    }
    return null;
  }

  loadAutorData(): void {
    if (this.data.autor) {
      const autor = this.data.autor;
      this.autorForm.patchValue({
        nombres: autor.nombres,
        apellidos: autor.apellidos,
        afiliacion: autor.afiliacion || '',
        orcid: autor.orcid || '',
        biografia: autor.biografia || '',
        fotoUrl: autor.fotoUrl || ''
      });
    }
  }

  onSubmit(): void {
    if (this.autorForm.invalid) {
      return;
    }

    this.loading = true;
    this.error = '';

    if (this.isEdit) {
      this.updateAutor();
    } else {
      this.createAutor();
    }
  }

  createAutor(): void {
    const formData = { ...this.autorForm.value };
    delete formData.confirmPassword;

    const registerRequest: RegisterRequest = formData;

    this.autorService.createAutor(registerRequest).subscribe({
      next: (response) => {
        console.log('Autor creado:', response);
        this.dialogRef.close(true);
      },
      error: (error) => {
        this.error = error.error?.error || 'Error al crear el autor';
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  updateAutor(): void {
    if (!this.data.autor?.id) return;

    const updateRequest: UpdateAutorRequest = this.autorForm.value;

    this.autorService.updateAutor(this.data.autor.id, updateRequest).subscribe({
      next: (response) => {
        console.log('Autor actualizado:', response);
        this.dialogRef.close(true);
      },
      error: (error) => {
        this.error = error.error?.error || 'Error al actualizar el autor';
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  onCancel(): void {
    this.dialogRef.close();
  }

  get f() {
    return this.autorForm.controls;
  }

  get modalTitle(): string {
    return this.isEdit ? 'Editar Autor' : 'Crear Autor';
  }

  get submitButtonText(): string {
    if (this.loading) {
      return this.isEdit ? 'Actualizando...' : 'Creando...';
    }
    return this.isEdit ? 'Actualizar' : 'Crear';
  }
}