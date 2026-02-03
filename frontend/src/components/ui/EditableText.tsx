'use client';

import React, { useState, useRef, useEffect } from 'react';
import { useEditableContent } from '@/context/EditableContentContext';
import { Pencil, Check, X } from 'lucide-react';

interface EditableTextProps {
  contentKey: string;
  defaultValue: string;
  as?: 'span' | 'p' | 'h1' | 'h2' | 'h3' | 'h4' | 'label';
  className?: string;
}

export function EditableText({ contentKey, defaultValue, as: Component = 'span', className = '' }: EditableTextProps) {
  const { getContent, updateContent, isEditMode } = useEditableContent();
  const [isEditing, setIsEditing] = useState(false);
  const [tempValue, setTempValue] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  const currentValue = getContent(contentKey, defaultValue);

  useEffect(() => {
    if (isEditing && inputRef.current) {
      inputRef.current.focus();
    }
  }, [isEditing]);

  const handleEdit = () => {
    setTempValue(currentValue);
    setIsEditing(true);
  };

  const handleSave = () => {
    updateContent(contentKey, tempValue);
    setIsEditing(false);
  };

  const handleCancel = () => {
    setIsEditing(false);
    setTempValue('');
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSave();
    } else if (e.key === 'Escape') {
      handleCancel();
    }
  };

  if (isEditing) {
    return (
      <span className="inline-flex items-center gap-2">
        <input
          ref={inputRef}
          type="text"
          value={tempValue}
          onChange={(e) => setTempValue(e.target.value)}
          onKeyDown={handleKeyDown}
          className="px-2 py-1 border border-blue-500 rounded text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <button
          onClick={handleSave}
          className="p-1 text-green-600 hover:bg-green-100 rounded"
          title="Save"
        >
          <Check size={16} />
        </button>
        <button
          onClick={handleCancel}
          className="p-1 text-red-600 hover:bg-red-100 rounded"
          title="Cancel"
        >
          <X size={16} />
        </button>
      </span>
    );
  }

  return (
    <Component className={`${className} ${isEditMode ? 'group relative inline-flex items-center gap-1' : ''}`}>
      {currentValue}
      {isEditMode && (
        <button
          onClick={handleEdit}
          className="opacity-0 group-hover:opacity-100 p-1 text-blue-600 hover:bg-blue-100 rounded transition-opacity"
          title="Edit"
        >
          <Pencil size={14} />
        </button>
      )}
    </Component>
  );
}
