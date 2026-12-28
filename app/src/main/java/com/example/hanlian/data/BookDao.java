package com.example.hanlian.data;

import com.example.hanlian.model.Book;
import com.example.hanlian.model.Paper;

import java.util.List;

public interface BookDao {
    // Adds new workbooks and newer versions, the answers stay
    void saveList(Book[] books);

    // The workbooks of one HSK level with the state of every question
    List<Book> getBooks(int level);

    String[] getAnswers(Book book);

    // Writes the answer that the paper has at this moment
    void saveAnswer(Paper paper, int position);

    // Keeps the result of all questions
    void saveResult(Book book);

    void clear(Book book);
}
